package com.financeme.api.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecurringExpenseRequest {

    private String title;

    private BigDecimal amount;

    private String category;

    // DAILY, WEEKLY, MONTHLY, YEARLY
    private String frequency;

    private LocalDate nextDueDate;
}