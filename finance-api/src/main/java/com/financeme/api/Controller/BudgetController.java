package com.financeme.api.Controller;

import com.financeme.api.Service.BudgetService;
import com.financeme.api.dto.BudgetRequest;
import com.financeme.api.dto.BudgetResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    // Create or update a monthly budget
    @PostMapping
    public ResponseEntity<BudgetResponse> saveBudget(
            Authentication authentication,
            @Valid @RequestBody BudgetRequest request
    ) {
        BudgetResponse response = budgetService.saveBudget(
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(response);
    }

    // Get budgets for a selected month
    @GetMapping
    public ResponseEntity<List<BudgetResponse>> getBudgets(
            Authentication authentication,
            @RequestParam Integer year,
            @RequestParam Integer month
    ) {
        List<BudgetResponse> response = budgetService.getBudgets(
                authentication.getName(),
                year,
                month
        );

        return ResponseEntity.ok(response);
    }

    // Delete a budget
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBudget(
            Authentication authentication,
            @PathVariable Long id
    ) {
        budgetService.deleteBudget(authentication.getName(), id);

        return ResponseEntity.ok("Budget deleted successfully");
    }
}