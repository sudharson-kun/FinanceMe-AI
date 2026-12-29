
package com.financeme.api.Service;

import com.financeme.api.dto.ExtractedTransaction;
import com.financeme.api.dto.StatementResponse;
import com.financeme.api.Service.parser.CsvStatementParser;
import com.financeme.api.Service.parser.PdfStatementParser;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatementService {

    private final PdfStatementParser pdfParser;
    private final CsvStatementParser csvParser;
    private final TransactionCategorizer categorizer;

    public StatementResponse processStatement(MultipartFile file)
            throws IOException {

        // 1. Validate uploaded file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a valid statement file");
        }

        // 2. Validate file size (10 MB)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "File size must not exceed 10MB");
        }

        // 3. Validate filename
        String fileName = file.getOriginalFilename();

        if (fileName == null || !fileName.contains(".")) {
            throw new IllegalArgumentException(
                    "Invalid file name");
        }

        // 4. Identify file extension
        String extension = fileName.substring(
                fileName.lastIndexOf('.') + 1
        ).toLowerCase(Locale.ROOT);

        // 5. Extract transactions
        List<ExtractedTransaction> transactions;

        switch (extension) {
            case "csv" ->
                    transactions = csvParser.parse(file);

            case "pdf" ->
                    transactions = pdfParser.parse(file);

            default ->
                    throw new IllegalArgumentException(
                            "Only PDF and CSV files are supported");
        }

        // 6. Categorize every transaction
        transactions = transactions.stream()
                .map(t -> new ExtractedTransaction(
                        t.transactionDate(),
                        t.description(),
                        t.debit(),
                        t.credit(),
                        t.amount(),
                        t.type(),
                        categorizer.categorize(t.description())
                ))
                .toList();

        // 7. Calculate total income
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> "INCOME".equals(t.type()))
                .map(ExtractedTransaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 8. Calculate total expenses
        BigDecimal totalExpenses = transactions.stream()
                .filter(t -> "EXPENSE".equals(t.type()))
                .map(ExtractedTransaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 9. Calculate category-wise expenses
        Map<String, BigDecimal> categoryExpenses =
                transactions.stream()
                        .filter(t -> "EXPENSE".equals(t.type()))
                        .collect(Collectors.groupingBy(
                                ExtractedTransaction::category,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        ExtractedTransaction::amount,
                                        BigDecimal::add
                                )
                        ));

        // 10. Return statement summary
        return new StatementResponse(
                fileName,
                transactions.size(),
                totalIncome,
                totalExpenses,
                categoryExpenses,
                transactions
        );
    }
}
