
package com.financeme.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record FinancialRecommendationResponse(
        String period,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal savings,
        List<String> recommendations
) {
}
