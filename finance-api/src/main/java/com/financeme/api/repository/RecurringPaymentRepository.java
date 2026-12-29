
package com.financeme.api.repository;

import com.financeme.api.entity.RecurringPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecurringPaymentRepository
        extends JpaRepository<RecurringPayment, Long> {

    boolean existsByTransactionId(Long transactionId);

    List<RecurringPayment> findByRecurringExpenseIdOrderByPaymentDateDesc(
            Long recurringExpenseId
    );

    List<RecurringPayment> findByRecurringExpenseUserIdOrderByPaymentDateDesc(
            Long userId
    );
}