
package com.financeme.api.Service;

import com.financeme.api.dto.FinancialGoalRequest;
import com.financeme.api.dto.FinancialGoalResponse;
import com.financeme.api.entity.FinancialGoal;
import com.financeme.api.entity.User;
import com.financeme.api.repository.FinancialGoalRepository;
import com.financeme.api.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancialGoalService {

    private final FinancialGoalRepository goalRepository;
    private final UserRepository userRepository;

    @Transactional
    public FinancialGoalResponse createGoal(
            String email,
            FinancialGoalRequest request
    ) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FinancialGoal goal = FinancialGoal.builder()
                .title(request.title().trim())
                .description(request.description())
                .targetAmount(request.targetAmount())
                .savedAmount(BigDecimal.ZERO)
                .targetDate(request.targetDate())
                .status("IN_PROGRESS")
                .user(user)
                .build();

        return buildResponse(goalRepository.save(goal));
    }

    @Transactional(readOnly = true)
    public List<FinancialGoalResponse> getGoals(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return goalRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::buildResponse)
                .toList();
    }

    @Transactional
    public FinancialGoalResponse addSavings(
            String email,
            Long goalId,
            BigDecimal amount
    ) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Savings amount must be greater than zero");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FinancialGoal goal = goalRepository
                .findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new RuntimeException("Goal not found"));

        if ("COMPLETED".equals(goal.getStatus())) {
            throw new RuntimeException("This goal is already completed");
        }

        BigDecimal newSavedAmount = goal.getSavedAmount().add(amount);

        if (newSavedAmount.compareTo(goal.getTargetAmount()) > 0) {
            throw new RuntimeException(
                    "Savings amount exceeds the remaining goal amount"
            );
        }

        goal.setSavedAmount(newSavedAmount);

        if (newSavedAmount.compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus("COMPLETED");
        }

        return buildResponse(goalRepository.save(goal));
    }

    @Transactional
    public void deleteGoal(String email, Long goalId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        FinancialGoal goal = goalRepository
                .findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new RuntimeException("Goal not found"));

        goalRepository.delete(goal);
    }

    private FinancialGoalResponse buildResponse(FinancialGoal goal) {

        BigDecimal remaining = goal.getTargetAmount()
                .subtract(goal.getSavedAmount());

        BigDecimal percentage = goal.getSavedAmount()
                .multiply(BigDecimal.valueOf(100))
                .divide(goal.getTargetAmount(), 2, RoundingMode.HALF_UP);

        return new FinancialGoalResponse(
                goal.getId(),
                goal.getTitle(),
                goal.getDescription(),
                goal.getTargetAmount(),
                goal.getSavedAmount(),
                remaining,
                percentage,
                goal.getTargetDate(),
                goal.getStatus()
        );
    }
}
