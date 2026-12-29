
package com.financeme.api.repository;

import com.financeme.api.entity.RecurringReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface RecurringReminderRepository
        extends JpaRepository<RecurringReminder, Long> {

    boolean existsByRecurringExpenseIdAndDueDate(
            Long recurringExpenseId,
            LocalDate dueDate
    );
}
