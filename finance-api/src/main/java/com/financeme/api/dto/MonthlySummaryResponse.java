
package com.financeme.api.dto;

import java.math.BigDecimal;
import java.util.Map;

public record MonthlySummaryResponse(
        String month,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal savings,
        BigDecimal savingsRate,
        Map<String, BigDecimal> categoryExpenses
) {}
