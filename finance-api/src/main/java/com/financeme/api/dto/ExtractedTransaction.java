
package com.financeme.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExtractedTransaction(
        LocalDate transactionDate,
        String description,
        BigDecimal debit,
        BigDecimal credit,
        BigDecimal amount,
        String type,
        String category
) {


    public ExtractedTransaction(
            LocalDate transactionDate,
            String description,
            BigDecimal debit,
            BigDecimal credit,
            BigDecimal amount,
            String type
    ) {
        this(transactionDate, description, debit, credit,
                amount, type, "UNCATEGORIZED");
    }

    public ExtractedTransaction withCategory(String newCategory) {
        return new ExtractedTransaction(
                transactionDate,
                description,
                debit,
                credit,
                amount,
                type,
                newCategory
        );
    }
}
