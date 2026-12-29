
package com.financeme.api.Controller;

import com.financeme.api.dto.CategoryExpenseResponse;
import com.financeme.api.dto.ExtractedTransaction;
import com.financeme.api.dto.MonthlyAnalyticsResponse;
import com.financeme.api.dto.MonthlySummaryResponse;
import com.financeme.api.entity.Transaction;
import com.financeme.api.entity.User;
import com.financeme.api.repository.UserRepository;
import com.financeme.api.Service.TransactionService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    // Get authenticated user's ID
    private Long getUserId(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        return user.getId();
    }

    // 1. Confirm and save transactions
    @PostMapping("/confirm")
    public ResponseEntity<List<Transaction>> confirmTransactions(
            @RequestBody List<ExtractedTransaction> transactions,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        List<Transaction> savedTransactions =
                transactionService.saveTransactions(transactions, userId);

        return ResponseEntity.ok(savedTransactions);
    }

    // 2. Get all transactions
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions(
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                transactionService.getAllTransactions(userId)
        );
    }

    // 3. Delete transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        transactionService.deleteTransaction(id, userId);

        return ResponseEntity.noContent().build();
    }

    // 4. Monthly financial summary
    @GetMapping("/summary/monthly")
    public ResponseEntity<MonthlySummaryResponse> getMonthlySummary(
            @RequestParam int year,
            @RequestParam int month,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                transactionService.getMonthlySummary(year, month, userId)
        );
    }

    // 5. Monthly transaction history
    @GetMapping("/monthly")
    public ResponseEntity<List<Transaction>> getMonthlyTransactions(
            @RequestParam int year,
            @RequestParam int month,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                transactionService.getMonthlyTransactions(
                        year, month, userId)
        );
    }

    // 6. Last 6 months analytics
    @GetMapping("/analytics/monthly")
    public ResponseEntity<List<MonthlyAnalyticsResponse>>
    getMonthlyAnalytics(Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                transactionService.getMonthlyAnalytics(userId)
        );
    }

    // 7. Category analytics
    @GetMapping("/analytics/categories")
    public ResponseEntity<List<CategoryExpenseResponse>>
    getCategoryExpenseAnalytics(
            @RequestParam int year,
            @RequestParam int month,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                transactionService.getCategoryExpenseAnalytics(
                        year, month, userId)
        );
    }
    // 8. Get transaction by ID
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                transactionService.getTransactionById(id, userId)
        );
    }
    // Match an existing transaction with a recurring expense
    @PostMapping("/{id}/match-recurring")
    public ResponseEntity<String> matchRecurringPayment(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        String result = transactionService.matchExistingTransaction(id, userId);

        return ResponseEntity.ok(result);
    }
}
