package com.financeme.api.dto;

import java.math.BigDecimal;

public record BudgetResponse(

        Long id,
        String category,
        BigDecimal budgetAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal usagePercentage,
        String status,
        Integer month,
        Integer year

) {}