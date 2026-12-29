
package com.financeme.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FinancialGoalRequest(

        @NotBlank(message = "Goal title is required")
        @Size(max = 150)
        String title,

        @Size(max = 500)
        String description,

        @NotNull(message = "Target amount is required")
        @DecimalMin(value = "0.01")
        BigDecimal targetAmount,

        @NotNull(message = "Target date is required")
        @Future(message = "Target date must be in the future")
        LocalDate targetDate

) {}
