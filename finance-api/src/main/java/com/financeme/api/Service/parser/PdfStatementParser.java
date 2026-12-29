
package com.financeme.api.Service.parser;

import com.financeme.api.dto.ExtractedTransaction;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PdfStatementParser {

    private static final Pattern DATE_PATTERN = Pattern.compile(
            "^(\\d{2}[-/](?:\\d{2}|[A-Za-z]{3})[-/]\\d{4})\\s*(.*)$"
    );

    private static final Pattern MONEY_PATTERN = Pattern.compile(
            "(?<![A-Za-z])(?:\\d{1,3}(?:,\\d{3})+|\\d+)\\.\\d{2}"
    );

    public List<ExtractedTransaction> parse(MultipartFile file)
            throws IOException {

        String text;

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            stripper.setSortByPosition(true);

            text = stripper.getText(document);
        }

        List<ExtractedTransaction> transactions = new ArrayList<>();

        BigDecimal previousBalance = null;

        StringBuilder currentTransaction = new StringBuilder();

        LocalDate currentDate = null;

        for (String line : text.split("\\R")) {

            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                continue;
            }

            String lower = trimmed.toLowerCase(Locale.ROOT);

            // Opening balance
            if (lower.startsWith("opening balance")) {

                List<BigDecimal> values = extractMoney(trimmed);

                if (!values.isEmpty()) {
                    previousBalance = values.get(values.size() - 1);
                }

                continue;
            }

            // Ignore closing balance
            if (lower.startsWith("closing balance")) {
                continue;
            }

            Matcher dateMatcher = DATE_PATTERN.matcher(trimmed);

            if (dateMatcher.matches()) {

                // Process previous transaction
                if (currentDate != null) {

                    previousBalance = processTransaction(
                            currentDate,
                            currentTransaction.toString(),
                            previousBalance,
                            transactions
                    );
                }

                currentDate = parseDate(dateMatcher.group(1));

                currentTransaction = new StringBuilder();

                currentTransaction.append(dateMatcher.group(2));

            } else if (currentDate != null) {

                // Append multiline transaction descriptions
                currentTransaction.append(" ")
                        .append(trimmed);
            }
        }

        // Process final transaction
        if (currentDate != null) {

            processTransaction(
                    currentDate,
                    currentTransaction.toString(),
                    previousBalance,
                    transactions
            );
        }

        if (transactions.isEmpty()) {

            throw new IllegalArgumentException(
                    "No transactions found. Please check the PDF statement format."
            );
        }

        return transactions;
    }

    private LocalDate parseDate(String value) {

        String[] patterns = {
                "dd-MM-yyyy",
                "dd/MM/yyyy",
                "dd-MMM-yyyy",
                "dd/MMM/yyyy"
        };

        for (String pattern : patterns) {

            try {

                return LocalDate.parse(
                        value,
                        DateTimeFormatter.ofPattern(
                                pattern,
                                Locale.ENGLISH
                        )
                );

            } catch (Exception ignored) {
                // Try the next date format
            }
        }

        throw new IllegalArgumentException(
                "Unsupported transaction date: " + value
        );
    }

    private BigDecimal processTransaction(
            LocalDate date,
            String row,
            BigDecimal previousBalance,
            List<ExtractedTransaction> transactions) {

        List<BigDecimal> values = extractMoney(row);

        if (values.isEmpty()) {
            return previousBalance;
        }

        // The last monetary value is the running balance.
        BigDecimal currentBalance =
                values.get(values.size() - 1);

        if (previousBalance == null) {
            return currentBalance;
        }

        BigDecimal difference =
                currentBalance.subtract(previousBalance);

        // No balance movement
        if (difference.compareTo(BigDecimal.ZERO) == 0) {
            return currentBalance;
        }

        BigDecimal debit = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;

        String type;

        if (difference.compareTo(BigDecimal.ZERO) < 0) {

            debit = difference.abs();

            type = "EXPENSE";

        } else {

            credit = difference;

            type = "INCOME";
        }

        BigDecimal amount = difference.abs();

        String description = cleanDescription(row);

        if (description.isBlank()) {
            description = "Bank transaction";
        }

        String category = categorize(description, type);

        transactions.add(new ExtractedTransaction(
                date,
                description,
                debit,
                credit,
                amount,
                type,
                category
        ));

        return currentBalance;
    }

    private List<BigDecimal> extractMoney(String text) {

        List<BigDecimal> values = new ArrayList<>();

        Matcher matcher = MONEY_PATTERN.matcher(text);

        while (matcher.find()) {

            String value = matcher.group().replace(",", "");

            values.add(new BigDecimal(value));
        }

        return values;
    }

    private String cleanDescription(String row) {

        // Remove monetary values
        String description = MONEY_PATTERN
                .matcher(row)
                .replaceAll(" ");

        // Remove cheque reference numbers
        description = description.replaceAll(
                "(?i)\\bChq:\\s*\\S+",
                " "
        );

        // Remove page footer text
        description = description.replaceAll(
                "(?i)\\bpage\\s+\\d+\\b",
                " "
        );

        // Normalize spaces
        description = description
                .replaceAll("\\s+", " ")
                .trim();

        return description;
    }

    private String categorize(String description, String type) {

        if ("INCOME".equals(type)) {
            return "INCOME";
        }

        String value = description.toLowerCase(Locale.ROOT);

        // Food
        if (value.contains("cafe")
                || value.contains("restaurant")
                || value.contains("hotel")
                || value.contains("food")
                || value.contains("tea")
                || value.contains("snacks")
                || value.contains("sweets")) {

            return "FOOD";
        }

        // Transport
        if (value.contains("petrol")
                || value.contains("fuel")
                || value.contains("diesel")
                || value.contains("transport")) {

            return "TRANSPORT";
        }

        // Health
        if (value.contains("pharmacy")
                || value.contains("hospital")
                || value.contains("medical")) {

            return "HEALTH";
        }

        // Investment
        if (value.contains("groww")
                || value.contains("invest")) {

            return "INVESTMENT";
        }

        // Shopping
        if (value.contains("reliance")
                || value.contains("store")
                || value.contains("purchase")
                || value.contains("amazon")
                || value.contains("flipkart")) {

            return "SHOPPING";
        }

        // Bills
        if (value.contains("power grid")
                || value.contains("minbal charges")
                || value.contains("electricity")
                || value.contains("recharge")) {

            return "BILLS";
        }

        // UPI transfers and other transactions
        return "OTHER";
    }
}
