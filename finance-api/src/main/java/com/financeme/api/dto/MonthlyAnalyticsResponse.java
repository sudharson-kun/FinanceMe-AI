
package com.financeme.api.dto;

import java.math.BigDecimal;

public record MonthlyAnalyticsResponse(
        String month,
        BigDecimal income,
        BigDecimal expenses
) {}
