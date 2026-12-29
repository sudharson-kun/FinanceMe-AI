
package com.financeme.api.Service;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    public void sendEmail(
            String to,
            String subject,
            String body) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    public void sendRecurringReminder(
            String to,
            String expenseTitle,
            String amount,
            String dueDate) {

        String subject =
                "Upcoming Payment Reminder - " + expenseTitle;

        String body =
                "Hello!\n\n" +
                        "This is a reminder from FinanceMe AI.\n\n" +
                        "Your upcoming recurring payment is due in 3 days.\n\n" +
                        "Expense: " + expenseTitle + "\n" +
                        "Amount: " + amount + "\n" +
                        "Due Date: " + dueDate + "\n\n" +
                        "Please ensure sufficient balance for this payment.\n\n" +
                        "Thank you,\n" +
                        "FinanceMe AI";

        sendEmail(to, subject, body);
    }
}
