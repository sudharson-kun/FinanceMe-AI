package com.financeme.api.Service;

import com.financeme.api.dto.BudgetRequest;
import com.financeme.api.dto.BudgetResponse;
import com.financeme.api.entity.Budget;
import com.financeme.api.entity.User;
import com.financeme.api.repository.BudgetRepository;
import com.financeme.api.repository.TransactionRepository;
import com.financeme.api.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public BudgetResponse saveBudget(String email, BudgetRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String category = request.category().trim().toUpperCase();

        Budget budget = budgetRepository
                .findByUserIdAndCategoryAndYearAndMonth(
                        user.getId(),
                        category,
                        request.year(),
                        request.month()
                )
                .orElseGet(Budget::new);

        budget.setUser(user);
        budget.setCategory(category);
        budget.setAmount(request.amount());
        budget.setMonth(request.month());
        budget.setYear(request.year());

        Budget saved = budgetRepository.save(budget);

        return buildBudgetResponse(saved, user.getId());
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgets(
            String email,
            Integer year,
            Integer month
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return budgetRepository
                .findByUserIdAndYearAndMonthOrderByCategoryAsc(
                        user.getId(), year, month
                )
                .stream()
                .map(budget -> buildBudgetResponse(budget, user.getId()))
                .toList();
    }

    private BudgetResponse buildBudgetResponse(
            Budget budget,
            Long userId
    ) {

        LocalDate startDate = LocalDate.of(
                budget.getYear(), budget.getMonth(), 1
        );

        LocalDate endDate = startDate.plusMonths(1);

        BigDecimal spent = transactionRepository.getCategoryExpenseTotal(
                userId,
                budget.getCategory(),
                startDate,
                endDate
        );

        if (spent == null) {
            spent = BigDecimal.ZERO;
        }

        BigDecimal remaining = budget.getAmount().subtract(spent);

        BigDecimal percentage = spent
                .multiply(BigDecimal.valueOf(100))
                .divide(budget.getAmount(), 2, RoundingMode.HALF_UP);

        String status;

        if (percentage.compareTo(BigDecimal.valueOf(100)) >= 0) {
            status = "EXCEEDED";
        } else if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
            status = "WARNING";
        } else {
            status = "SAFE";
        }

        return new BudgetResponse(
                budget.getId(),
                budget.getCategory(),
                budget.getAmount(),
                spent,
                remaining,
                percentage,
                status,
                budget.getMonth(),
                budget.getYear()
        );
    }

    @Transactional
    public void deleteBudget(String email, Long budgetId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Budget budget = budgetRepository
                .findByIdAndUserId(budgetId, user.getId())
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        budgetRepository.delete(budget);
    }
}