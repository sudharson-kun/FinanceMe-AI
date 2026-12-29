
package com.financeme.api.Service;

import com.financeme.api.dto.RecurringExpenseRequest;
import com.financeme.api.dto.RecurringExpenseResponse;
import com.financeme.api.dto.RecurringPaymentResponse;

import com.financeme.api.entity.RecurringExpense;
import com.financeme.api.entity.RecurringPayment;
import com.financeme.api.entity.User;

import com.financeme.api.repository.RecurringExpenseRepository;
import com.financeme.api.repository.RecurringPaymentRepository;
import com.financeme.api.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecurringExpenseService {

    private final RecurringExpenseRepository recurringExpenseRepository;
    private final RecurringPaymentRepository recurringPaymentRepository;
    private final UserRepository userRepository;

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Transactional
    public RecurringExpenseResponse createExpense(
            RecurringExpenseRequest request,
            String email) {

        validateRequest(request);

        User user = getUser(email);

        RecurringExpense expense = RecurringExpense.builder()
                .title(request.getTitle())
                .amount(request.getAmount())
                .category(request.getCategory())
                .frequency(request.getFrequency().toUpperCase())
                .nextDueDate(request.getNextDueDate())
                .active(true)
                .user(user)
                .build();

        return mapToResponse(recurringExpenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<RecurringExpenseResponse> getExpenses(String email) {

        User user = getUser(email);

        return recurringExpenseRepository
                .findByUserIdOrderByNextDueDateAsc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public void deleteExpense(Long id, String email) {

        User user = getUser(email);

        RecurringExpense expense = recurringExpenseRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new RuntimeException("Recurring expense not found"));

        // Delete payment history first
        List<RecurringPayment> payments =
                recurringPaymentRepository
                        .findByRecurringExpenseIdOrderByPaymentDateDesc(id);

        recurringPaymentRepository.deleteAll(payments);

        recurringExpenseRepository.delete(expense);
    }

    // Get payment history for one recurring expense
    @Transactional(readOnly = true)
    public List<RecurringPaymentResponse> getPaymentHistory(
            Long recurringExpenseId,
            String email) {

        User user = getUser(email);

        // Verify that this recurring expense belongs to the user
        recurringExpenseRepository
                .findByIdAndUserId(recurringExpenseId, user.getId())
                .orElseThrow(() ->
                        new RuntimeException("Recurring expense not found"));

        return recurringPaymentRepository
                .findByRecurringExpenseIdOrderByPaymentDateDesc(
                        recurringExpenseId)
                .stream()
                .map(this::mapToPaymentResponse)
                .toList();
    }

    private RecurringPaymentResponse mapToPaymentResponse(
            RecurringPayment payment) {

        return RecurringPaymentResponse.builder()
                .id(payment.getId())
                .recurringExpenseId(
                        payment.getRecurringExpense().getId())
                .title(payment.getRecurringExpense().getTitle())
                .paidAmount(payment.getPaidAmount())
                .paymentDate(payment.getPaymentDate())
                .transactionDescription(
                        payment.getTransaction().getDescription())
                .build();
    }

    private void validateRequest(RecurringExpenseRequest request) {

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new RuntimeException("Title is required");
        }

        if (request.getAmount() == null ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        if (request.getCategory() == null || request.getCategory().isBlank()) {
            throw new RuntimeException("Category is required");
        }

        if (request.getFrequency() == null ||
                !List.of("DAILY", "WEEKLY", "MONTHLY", "YEARLY")
                        .contains(request.getFrequency().toUpperCase())) {
            throw new RuntimeException(
                    "Frequency must be DAILY, WEEKLY, MONTHLY or YEARLY");
        }

        if (request.getNextDueDate() == null) {
            throw new RuntimeException("Next due date is required");
        }
    }

    private RecurringExpenseResponse mapToResponse(
            RecurringExpense expense) {

        LocalDate today = LocalDate.now();

        String status;

        if (expense.getLastPaidDate() != null
                && expense.getLastPaidDate().equals(today)) {
            status = "PAID";
        } else if (expense.getNextDueDate().isBefore(today)) {
            status = "OVERDUE";
        } else {
            status = "UPCOMING";
        }


        return RecurringExpenseResponse.builder()
                .id(expense.getId())
                .title(expense.getTitle())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .frequency(expense.getFrequency())
                .nextDueDate(expense.getNextDueDate())
                .lastPaidDate(expense.getLastPaidDate())
                .active(expense.getActive())
                .status(status)
                .build();
    }
}
