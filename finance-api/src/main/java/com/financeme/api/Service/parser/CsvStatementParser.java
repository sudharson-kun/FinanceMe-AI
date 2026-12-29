
package com.financeme.api.Service.parser;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.financeme.api.dto.ExtractedTransaction;

@Component
public class CsvStatementParser {

    public List<ExtractedTransaction> parse(MultipartFile file)
            throws IOException {

        List<ExtractedTransaction> transactions = new ArrayList<>();

        try (Reader reader = new InputStreamReader(
                file.getInputStream(), StandardCharsets.UTF_8);

             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreHeaderCase(true)
                     .setTrim(true)
                     .get()
                     .parse(reader)) {

            for (CSVRecord record : parser) {

                LocalDate date = LocalDate.parse(record.get("Date"));

                String description = record.get("Description");

                BigDecimal debit =
                        new BigDecimal(record.get("Debit"));

                BigDecimal credit =
                        new BigDecimal(record.get("Credit"));

                if (debit.signum() < 0 || credit.signum() < 0
                        || (debit.signum() > 0 && credit.signum() > 0)
                        || (debit.signum() == 0 && credit.signum() == 0)) {
                    throw new IllegalArgumentException(
                            "Invalid debit/credit values in CSV record "
                                    + record.getRecordNumber());
                }

                String type = credit.signum() > 0
                        ? "INCOME"
                        : "EXPENSE";

                BigDecimal amount = credit.signum() > 0
                        ? credit
                        : debit;

                transactions.add(new ExtractedTransaction(
                        date,
                        description,
                        debit,
                        credit,
                        amount,
                        type
                ));
            }
        }

        return transactions;
    }
}
