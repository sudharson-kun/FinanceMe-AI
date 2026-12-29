
package com.financeme.api.Service;

import com.financeme.api.dto.*;
import com.financeme.api.entity.Transaction;
import com.financeme.api.entity.User;
import com.financeme.api.entity.RecurringExpense;
import com.financeme.api.entity.RecurringPayment;

import com.financeme.api.repository.TransactionRepository;
import com.financeme.api.repository.UserRepository;
import com.financeme.api.repository.RecurringExpenseRepository;
import com.financeme.api.repository.RecurringPaymentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final RecurringExpenseRepository recurringExpenseRepository;
    private final RecurringPaymentRepository recurringPaymentRepository;

    // Get authenticated user
    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // Save one transaction and automatically match recurring payments
    @Transactional
    public Transaction saveTransaction(
            ExtractedTransaction extracted,
            Long userId) {

        Transaction transaction = Transaction.builder()
                .transactionDate(extracted.transactionDate())
                .description(extracted.description())
                .debit(extracted.debit())
                .credit(extracted.credit())
                .amount(extracted.amount())
                .type(extracted.type())
                .category(extracted.category())
                .user(getUser(userId))
                .build();

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        matchRecurringPayment(savedTransaction, userId);

        return savedTransaction;
    }

    // Save multiple transactions and automatically match recurring payments
    @Transactional
    public List<Transaction> saveTransactions(
            List<ExtractedTransaction> extractedTransactions,
            Long userId) {

        User user = getUser(userId);

        List<Transaction> transactions = extractedTransactions.stream()
                .map(extracted -> Transaction.builder()
                        .transactionDate(extracted.transactionDate())
                        .description(extracted.description())
                        .debit(extracted.debit())
                        .credit(extracted.credit())
                        .amount(extracted.amount())
                        .type(extracted.type())
                        .category(extracted.category())
                        .user(user)
                        .build())
                .toList();

        List<Transaction> savedTransactions =
                transactionRepository.saveAll(transactions);

        // Check every saved transaction for recurring payment matches
        for (Transaction transaction : savedTransactions) {
            matchRecurringPayment(transaction, userId);
        }

        return savedTransactions;
    }

    // Automatically match a bank transaction with a recurring expense
    private void matchRecurringPayment(
            Transaction transaction,
            Long userId) {

        if (transaction.getTransactionDate() == null
                || transaction.getDescription() == null
                || !"EXPENSE".equalsIgnoreCase(transaction.getType())) {
            return;
        }

        // Avoid matching the same transaction twice
        if (recurringPaymentRepository.existsByTransactionId(
                transaction.getId())) {
            return;
        }

        BigDecimal transactionAmount = transaction.getAmount();

        if (transactionAmount == null) {
            transactionAmount = transaction.getDebit();
        }

        if (transactionAmount == null
                || transactionAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        String description = normalize(transaction.getDescription());

        LocalDate paymentDate = transaction.getTransactionDate();

        List<RecurringExpense> recurringExpenses =
                recurringExpenseRepository
                        .findByUserIdAndActiveTrueOrderByNextDueDateAsc(userId);

        for (RecurringExpense expense : recurringExpenses) {

            if (expense.getNextDueDate() == null
                    || expense.getAmount() == null
                    || expense.getTitle() == null) {
                continue;
            }

            // Merchant name must match
            String title = normalize(expense.getTitle());

            if (!merchantMatches(title, description)) {
                continue;
            }

            // Payment amount must match exactly
            if (transactionAmount.compareTo(expense.getAmount()) != 0) {
                continue;
            }

            // Payment must be within 5 days of the due date
            LocalDate dueDate = expense.getNextDueDate();

            LocalDate earliestDate = dueDate.minusDays(5);
            LocalDate latestDate = dueDate.plusDays(5);

            if (paymentDate.isBefore(earliestDate)
                    || paymentDate.isAfter(latestDate)) {
                continue;
            }

            // Save payment history
            RecurringPayment payment = RecurringPayment.builder()
                    .recurringExpense(expense)
                    .transaction(transaction)
                    .paidAmount(transactionAmount)
                    .paymentDate(paymentDate)
                    .build();

            recurringPaymentRepository.save(payment);

            // Update latest payment date
            expense.setLastPaidDate(paymentDate);

            // Advance the next due date
            LocalDate nextDueDate = advanceDueDate(
                    expense.getNextDueDate(),
                    expense.getFrequency(),
                    paymentDate
            );

            expense.setNextDueDate(nextDueDate);

            recurringExpenseRepository.save(expense);

            // One transaction should match only one recurring expense
            break;
        }
    }

    // Check whether merchant name matches transaction description
    private boolean merchantMatches(
            String title,
            String description) {

        if (title.isBlank() || description.isBlank()) {
            return false;
        }

        if (description.contains(title) || title.contains(description)) {
            return true;
        }

        // Allow a meaningful word in the recurring title to match
        String[] words = title.split(" ");

        for (String word : words) {
            if (word.length() >= 3 && description.contains(word)) {
                return true;
            }
        }

        return false;
    }

    // Normalize merchant names while preserving spaces
    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9 ]", "")
                .trim()
                .replaceAll("\\s+", " ");
    }

    // Calculate next recurring due date
    private LocalDate advanceDueDate(
            LocalDate currentDueDate,
            String frequency,
            LocalDate paymentDate) {

        LocalDate nextDate = switch (
                frequency.toUpperCase(Locale.ROOT)) {

            case "DAILY" -> currentDueDate.plusDays(1);

            case "WEEKLY" -> currentDueDate.plusWeeks(1);

            case "MONTHLY" -> currentDueDate.plusMonths(1);

            case "YEARLY" -> currentDueDate.plusYears(1);

            default -> throw new IllegalArgumentException(
                    "Invalid recurring expense frequency: " + frequency);
        };

        // Keep advancing if the payment date is later than the next due date
        while (!nextDate.isAfter(paymentDate)) {

            nextDate = switch (
                    frequency.toUpperCase(Locale.ROOT)) {

                case "DAILY" -> nextDate.plusDays(1);

                case "WEEKLY" -> nextDate.plusWeeks(1);

                case "MONTHLY" -> nextDate.plusMonths(1);

                case "YEARLY" -> nextDate.plusYears(1);

                default -> throw new IllegalArgumentException(
                        "Invalid recurring expense frequency: " + frequency);
            };
        }

        return nextDate;
    }

    // Get all transactions for logged-in user
    public List<Transaction> getAllTransactions(Long userId) {
        return transactionRepository.findByUserId(userId);
    }

    // Delete only user's transaction
    public void deleteTransaction(Long id, Long userId) {

        Transaction transaction = transactionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));

        transactionRepository.delete(transaction);
    }

    // Monthly financial summary
    public MonthlySummaryResponse getMonthlySummary(
            int year, int month, Long userId) {

        YearMonth yearMonth = validateMonth(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);

        BigDecimal totalIncome = transactionRepository.getTotalIncome(
                userId, startDate, endDate);

        BigDecimal totalExpenses = transactionRepository.getTotalExpenses(
                userId, startDate, endDate);

        BigDecimal savings = totalIncome.subtract(totalExpenses);

        BigDecimal savingsRate = BigDecimal.ZERO;

        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = savings.multiply(BigDecimal.valueOf(100))
                    .divide(totalIncome, 2, RoundingMode.HALF_UP);
        }

        List<Object[]> categoryResults =
                transactionRepository.getCategoryExpenses(
                        userId, startDate, endDate);

        Map<String, BigDecimal> categoryExpenses = new LinkedHashMap<>();

        for (Object[] result : categoryResults) {
            String category = (String) result[0];
            BigDecimal amount = new BigDecimal(result[1].toString());

            categoryExpenses.put(category, amount);
        }

        return new MonthlySummaryResponse(
                yearMonth.toString(),
                totalIncome,
                totalExpenses,
                savings,
                savingsRate,
                categoryExpenses
        );
    }

    // Get monthly transactions
    public List<Transaction> getMonthlyTransactions(
            int year, int month, Long userId) {

        YearMonth yearMonth = validateMonth(year, month);

        return transactionRepository
                .findByUserIdAndTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDesc(
                        userId,
                        yearMonth.atDay(1),
                        yearMonth.plusMonths(1).atDay(1)
                );
    }

    // Get category analytics
    public List<CategoryExpenseResponse> getCategoryExpenseAnalytics(
            int year, int month, Long userId) {

        YearMonth yearMonth = validateMonth(year, month);

        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);

        List<Object[]> results =
                transactionRepository.getCategoryExpenses(
                        userId, startDate, endDate);

        BigDecimal totalExpenses =
                transactionRepository.getTotalExpenses(
                        userId, startDate, endDate);

        List<CategoryExpenseResponse> analytics = new ArrayList<>();

        for (Object[] result : results) {

            String category = (String) result[0];

            BigDecimal amount =
                    new BigDecimal(result[1].toString());

            double percentage = 0.0;

            if (totalExpenses.compareTo(BigDecimal.ZERO) > 0) {
                percentage = amount.multiply(BigDecimal.valueOf(100))
                        .divide(totalExpenses, 2, RoundingMode.HALF_UP)
                        .doubleValue();
            }

            analytics.add(new CategoryExpenseResponse(
                    category, amount, percentage));
        }

        return analytics;
    }

    // Get last 6 months analytics
    public List<MonthlyAnalyticsResponse> getMonthlyAnalytics(Long userId) {

        YearMonth currentMonth = YearMonth.now();

        LocalDate startDate = currentMonth.minusMonths(5).atDay(1);
        LocalDate endDate = currentMonth.plusMonths(1).atDay(1);

        List<Object[]> results =
                transactionRepository.getMonthlyAnalytics(
                        userId, startDate, endDate);

        Map<String, MonthlyAnalyticsResponse> monthlyData = new HashMap<>();

        for (Object[] result : results) {

            String month = (String) result[0];

            BigDecimal income = new BigDecimal(result[1].toString());
            BigDecimal expenses = new BigDecimal(result[2].toString());

            monthlyData.put(month, new MonthlyAnalyticsResponse(
                    month, income, expenses));
        }

        List<MonthlyAnalyticsResponse> analytics = new ArrayList<>();

        for (int i = 0; i < 6; i++) {

            YearMonth month = currentMonth.minusMonths(5 - i);
            String monthKey = month.toString();

            analytics.add(monthlyData.getOrDefault(
                    monthKey,
                    new MonthlyAnalyticsResponse(
                            monthKey,
                            BigDecimal.ZERO,
                            BigDecimal.ZERO)
            ));
        }

        return analytics;
    }

    // Validate year and month
    private YearMonth validateMonth(int year, int month) {

        try {
            return YearMonth.of(year, month);
        } catch (java.time.DateTimeException exception) {
            throw new IllegalArgumentException("Invalid year or month");
        }
    }
    // Match an already-saved transaction with a recurring expense
    @Transactional
    public String matchExistingTransaction(Long transactionId, Long userId) {

        Transaction transaction = transactionRepository
                .findByIdAndUserId(transactionId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));

        // Prevent duplicate payment records
        if (recurringPaymentRepository.existsByTransactionId(transactionId)) {
            return "This transaction is already linked to a recurring payment.";
        }

        // Run the existing matching logic
        matchRecurringPayment(transaction, userId);

        // Check whether matching succeeded
        if (recurringPaymentRepository.existsByTransactionId(transactionId)) {
            return "Recurring payment matched successfully.";
        }

        return "No matching recurring expense found. Check amount, merchant name and payment date.";
    }
    // Get a single transaction by ID
    public Transaction getTransactionById(Long id, Long userId) {

        return transactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));
    }
}
