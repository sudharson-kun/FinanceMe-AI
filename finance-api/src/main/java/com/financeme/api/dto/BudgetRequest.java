package com.financeme.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BudgetRequest(

        @NotBlank(message = "Category is required")
        String category,

        @NotNull(message = "Budget amount is required")
        @DecimalMin(value = "0.01", message = "Budget must be greater than zero")
        BigDecimal amount,

        @NotNull
        @Min(1)
        @Max(12)
        Integer month,

        @NotNull
        @Min(2000)
        Integer year

) {}