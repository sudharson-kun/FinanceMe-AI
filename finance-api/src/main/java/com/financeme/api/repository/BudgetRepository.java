package com.financeme.api.repository;

import com.financeme.api.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserIdAndYearAndMonthOrderByCategoryAsc(
            Long userId,
            Integer year,
            Integer month
    );

    Optional<Budget> findByIdAndUserId(Long id, Long userId);

    Optional<Budget> findByUserIdAndCategoryAndYearAndMonth(
            Long userId,
            String category,
            Integer year,
            Integer month
    );
}