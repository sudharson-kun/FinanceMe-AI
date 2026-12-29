
package com.financeme.api.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class RecurringPaymentResponse {

    private Long id;

    private Long recurringExpenseId;

    private String title;

    private BigDecimal paidAmount;

    private LocalDate paymentDate;

    private String transactionDescription;
}
