
package com.financeme.api.dto;

import java.math.BigDecimal;

public record CategoryExpenseResponse(
        String category,
        BigDecimal totalAmount,
        double percentage
) {}
