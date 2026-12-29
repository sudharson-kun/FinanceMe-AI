
package com.financeme.api.Service;

import com.financeme.api.repository.RecurringExpenseRepository;
import com.financeme.api.repository.RecurringReminderRepository;
import com.financeme.api.entity.RecurringExpense;
import com.financeme.api.entity.RecurringReminder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecurringReminderService {

    private final RecurringExpenseRepository expenseRepository;
    private final RecurringReminderRepository reminderRepository;
    private final EmailService emailService;

    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void sendUpcomingPaymentReminders() {

        LocalDate today = LocalDate.now(
                ZoneId.of("Asia/Kolkata")
        );

        LocalDate reminderDate = today.plusDays(3);

        List<RecurringExpense> expenses =
                expenseRepository.findByActiveTrueAndNextDueDate(
                        reminderDate
                );

        log.info(
                "Checking recurring payment reminders for {}. Found {} expenses.",
                reminderDate,
                expenses.size()
        );

        for (RecurringExpense expense : expenses) {

            try {

                boolean alreadySent =
                        reminderRepository
                                .existsByRecurringExpenseIdAndDueDate(
                                        expense.getId(),
                                        expense.getNextDueDate()
                                );

                if (alreadySent) {
                    continue;
                }

                String userEmail = expense.getUser().getEmail();

                emailService.sendRecurringReminder(
                        userEmail,
                        expense.getTitle(),
                        expense.getAmount().toPlainString(),
                        expense.getNextDueDate().format(
                                DateTimeFormatter.ofPattern("dd-MM-yyyy")
                        )
                );

                RecurringReminder reminder = RecurringReminder.builder()
                        .recurringExpense(expense)
                        .dueDate(expense.getNextDueDate())
                        .sentAt(LocalDateTime.now())
                        .build();

                reminderRepository.save(reminder);

                log.info(
                        "Reminder sent successfully for expense ID: {}",
                        expense.getId()
                );

            } catch (Exception e) {

                log.error(
                        "Failed to send reminder for expense ID: {}",
                        expense.getId(),
                        e
                );
            }
        }
    }
}
