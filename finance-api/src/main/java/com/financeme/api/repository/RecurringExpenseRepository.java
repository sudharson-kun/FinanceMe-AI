package com.financeme.api.repository;

import com.financeme.api.entity.RecurringExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Repository
public interface RecurringExpenseRepository
        extends JpaRepository<RecurringExpense, Long> {

    List<RecurringExpense> findByUserIdOrderByNextDueDateAsc(Long userId);

    Optional<RecurringExpense> findByIdAndUserId(Long id, Long userId);

    List<RecurringExpense> findByUserIdAndActiveTrueOrderByNextDueDateAsc(Long userId);

    List<RecurringExpense> findByActiveTrueAndNextDueDate(LocalDate reminderDate);

    List<RecurringExpense> findByActiveTrueAndNextDueDateLessThanEqual(
            LocalDate date
    );
}
