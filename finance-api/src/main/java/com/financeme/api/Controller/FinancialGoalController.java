
package com.financeme.api.Controller;

import com.financeme.api.Service.FinancialGoalService;
import com.financeme.api.dto.FinancialGoalRequest;
import com.financeme.api.dto.FinancialGoalResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
@Validated
public class FinancialGoalController {

    private final FinancialGoalService goalService;

    // Create a financial goal
    @PostMapping
    public ResponseEntity<FinancialGoalResponse> createGoal(
            Authentication authentication,
            @Valid @RequestBody FinancialGoalRequest request
    ) {
        return ResponseEntity.ok(
                goalService.createGoal(
                        authentication.getName(),
                        request
                )
        );
    }

    // Get all financial goals
    @GetMapping
    public ResponseEntity<List<FinancialGoalResponse>> getGoals(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                goalService.getGoals(authentication.getName())
        );
    }

    // Add savings to a goal
    @PostMapping("/{id}/savings")
    public ResponseEntity<FinancialGoalResponse> addSavings(
            Authentication authentication,
            @PathVariable Long id,
            @RequestParam
            @NotNull
            @DecimalMin(value = "0.01")
            BigDecimal amount
    ) {
        return ResponseEntity.ok(
                goalService.addSavings(
                        authentication.getName(),
                        id,
                        amount
                )
        );
    }

    // Delete a goal
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteGoal(
            Authentication authentication,
            @PathVariable Long id
    ) {
        goalService.deleteGoal(authentication.getName(), id);

        return ResponseEntity.ok("Financial goal deleted successfully");
    }
}
