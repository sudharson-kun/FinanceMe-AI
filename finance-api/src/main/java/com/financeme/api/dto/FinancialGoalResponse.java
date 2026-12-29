
package com.financeme.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialGoalResponse(

        Long id,
        String title,
        String description,
        BigDecimal targetAmount,
        BigDecimal savedAmount,
        BigDecimal remainingAmount,
        BigDecimal progressPercentage,
        LocalDate targetDate,
        String status

) {}
