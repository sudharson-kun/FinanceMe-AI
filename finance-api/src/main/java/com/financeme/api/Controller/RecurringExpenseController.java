package com.financeme.api.Controller;

import com.financeme.api.Service.RecurringExpenseService;
import com.financeme.api.dto.RecurringExpenseRequest;

import com.financeme.api.dto.RecurringExpenseResponse;
import com.financeme.api.dto.RecurringPaymentResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-expenses")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecurringExpenseController {

    private final RecurringExpenseService recurringExpenseService;

    @PostMapping
    public ResponseEntity<RecurringExpenseResponse> createExpense(
            @RequestBody RecurringExpenseRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recurringExpenseService.createExpense(request, email));
    }

    @GetMapping
    public ResponseEntity<List<RecurringExpenseResponse>> getExpenses(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(recurringExpenseService.getExpenses(email));
    }
    @GetMapping("/{id}/payments")
    public ResponseEntity<List<RecurringPaymentResponse>> getPaymentHistory(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                recurringExpenseService.getPaymentHistory(id, email)
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExpense(
            @PathVariable Long id,
            Authentication authentication) {

        String email = authentication.getName();

        recurringExpenseService.deleteExpense(id, email);

        return ResponseEntity.ok("Recurring expense deleted successfully");
    }
}