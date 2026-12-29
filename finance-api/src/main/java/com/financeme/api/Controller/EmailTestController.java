
package com.financeme.api.Controller;

import com.financeme.api.Service.EmailService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EmailTestController {

    private final EmailService emailService;

    @PostMapping("/test")
    public ResponseEntity<String> sendTestEmail(
            Authentication authentication) {

        String userEmail = authentication.getName();

        emailService.sendEmail(
                userEmail,
                "FinanceMe AI - Email Test",
                "Hello!\n\n" +
                        "Your FinanceMe AI email notification system is working!\n\n" +
                        "You will receive reminders about upcoming recurring payments.\n\n" +
                        "Thank you,\nFinanceMe AI"
        );

        return ResponseEntity.ok(
                "Test email sent successfully to " + userEmail
        );
    }
}
