
package com.financeme.api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class RecurringExpenseResponse {

    private Long id;

    private String title;

    private BigDecimal amount;

    private String category;

    private String frequency;

    private LocalDate nextDueDate;

    private LocalDate lastPaidDate;

    private Boolean active;

    private String status;
}
