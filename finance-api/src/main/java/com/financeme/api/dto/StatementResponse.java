
package com.financeme.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record StatementResponse(
        String fileName,
        int totalTransactions,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        Map<String, BigDecimal> categoryExpenses,
        List<ExtractedTransaction> transactions
) {}
