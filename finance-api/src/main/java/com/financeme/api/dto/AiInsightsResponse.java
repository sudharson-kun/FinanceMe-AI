
package com.financeme.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record AiInsightsResponse(

        String period,

        BigDecimal totalIncome,

        BigDecimal totalExpenses,

        BigDecimal savings,

        List<CategoryAmount> topCategories,

        MonthlyComparison monthlyComparison,

        List<SpendingAlert> unusualSpending

) {

    public record CategoryAmount(
            String category,
            BigDecimal amount
    ) {}

    public record MonthlyComparison(
            BigDecimal previousMonthExpenses,
            BigDecimal currentMonthExpenses,
            BigDecimal expenseDifference,
            String status,
            List<CategoryComparison> categories
    ) {}

    public record CategoryComparison(
            String category,
            BigDecimal previousAmount,
            BigDecimal currentAmount,
            BigDecimal difference,
            String status
    ) {}

    public record SpendingAlert(
            String category,
            BigDecimal previousAmount,
            BigDecimal currentAmount,
            BigDecimal increase,
            BigDecimal percentageIncrease,
            String status
    ) {}
}
