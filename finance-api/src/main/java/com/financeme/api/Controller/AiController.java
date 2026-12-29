
package com.financeme.api.Controller;

import com.financeme.api.dto.ChatRequest;
import com.financeme.api.dto.ChatResponse;
import com.financeme.api.dto.AiInsightsResponse;
import com.financeme.api.Service.AiService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.financeme.api.dto.FinancialRecommendationResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        String reply = aiService.chat(
                request.message(),
                email
        );

        return ResponseEntity.ok(new ChatResponse(reply));
    }

    @GetMapping("/insights")
    public ResponseEntity<AiInsightsResponse> getInsights(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Authentication authentication) {

        String email = authentication.getName();

        LocalDate currentDate = LocalDate.now();

        int selectedYear = year != null ? year : currentDate.getYear();
        int selectedMonth = month != null ? month : currentDate.getMonthValue();

        if (selectedMonth < 1 || selectedMonth > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        AiInsightsResponse insights =
                aiService.getInsights(email, selectedYear, selectedMonth);

        return ResponseEntity.ok(insights);
    }
    @GetMapping("/recommendations")
    public ResponseEntity<FinancialRecommendationResponse> getFinancialRecommendations(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Authentication authentication) {

        LocalDate currentDate = LocalDate.now();

        int selectedYear = year != null ? year : currentDate.getYear();
        int selectedMonth = month != null ? month : currentDate.getMonthValue();

        if (selectedMonth < 1 || selectedMonth > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        String email = authentication.getName();

        FinancialRecommendationResponse recommendations =
                aiService.getFinancialRecommendations(
                        email,
                        selectedYear,
                        selectedMonth
                );

        return ResponseEntity.ok(recommendations);
    }
}
