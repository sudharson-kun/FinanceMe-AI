
package com.financeme.api.Service;

import com.financeme.api.dto.AiInsightsResponse;
import com.financeme.api.entity.User;
import com.financeme.api.repository.UserRepository;
import com.financeme.api.repository.TransactionRepository;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import com.financeme.api.dto.FinancialRecommendationResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.DayOfWeek;
import java.util.*;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    private static final BigDecimal UNUSUAL_THRESHOLD =
            new BigDecimal("50");

    public AiService(
            ChatClient.Builder builder,
            UserRepository userRepository,
            TransactionRepository transactionRepository) {

        this.chatClient = builder.build();
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    // ==========================================
    // AI CHAT
    // ==========================================

    public String chat(String message, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Long userId = user.getId();

        LocalDate today = LocalDate.now();

        String question = message.toLowerCase();

        boolean compareMonths =
                question.contains("compare")
                        && (question.contains("month")
                        || question.contains("monthly"));

        boolean topThreeCategories =
                question.contains("top 3")
                        || question.contains("top three")
                        || question.contains("highest 3")
                        || question.contains("three highest");

        boolean unusualSpending =
                question.contains("unusual spending")
                        || question.contains("unusual expense")
                        || question.contains("spending spike")
                        || question.contains("abnormally high")
                        || question.contains("unusual increase");

        LocalDate startDate;
        LocalDate endDate;
        String period;

        // Date selection

        if (compareMonths || unusualSpending) {

            YearMonth currentMonth = YearMonth.now();

            startDate = currentMonth.atDay(1);
            endDate = currentMonth.plusMonths(1).atDay(1);

            period = "This month";

        } else if (question.contains("yesterday")) {

            startDate = today.minusDays(1);
            endDate = today;
            period = "Yesterday";

        } else if (question.contains("today")) {

            startDate = today;
            endDate = today.plusDays(1);
            period = "Today";

        } else if (question.contains("last week")) {

            LocalDate lastWeek = today.minusWeeks(1);

            startDate = lastWeek.with(DayOfWeek.MONDAY);
            endDate = startDate.plusWeeks(1);

            period = "Last week";

        } else if (question.contains("this week")) {

            startDate = today.with(DayOfWeek.MONDAY);
            endDate = startDate.plusWeeks(1);

            period = "This week";

        } else if (question.contains("last month")) {

            YearMonth lastMonth = YearMonth.now().minusMonths(1);

            startDate = lastMonth.atDay(1);
            endDate = lastMonth.plusMonths(1).atDay(1);

            period = "Last month";

        } else if (question.contains("all time")
                || question.contains("overall")
                || question.contains("total history")) {

            startDate = LocalDate.of(2000, 1, 1);
            endDate = today.plusDays(1);

            period = "All time";

        } else {

            YearMonth currentMonth = YearMonth.now();

            startDate = currentMonth.atDay(1);
            endDate = currentMonth.plusMonths(1).atDay(1);

            period = "This month";
        }

        // Financial totals

        BigDecimal totalIncome =
                transactionRepository.getTotalIncome(
                        userId, startDate, endDate);

        BigDecimal totalExpenses =
                transactionRepository.getTotalExpenses(
                        userId, startDate, endDate);

        if (totalIncome == null) totalIncome = BigDecimal.ZERO;
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;

        BigDecimal savings = totalIncome.subtract(totalExpenses);

        // Previous month dates

        YearMonth previousMonth = YearMonth.now().minusMonths(1);

        LocalDate previousStart = previousMonth.atDay(1);
        LocalDate previousEnd = previousMonth.plusMonths(1).atDay(1);

        BigDecimal previousIncome = BigDecimal.ZERO;
        BigDecimal previousExpenses = BigDecimal.ZERO;
        BigDecimal previousSavings = BigDecimal.ZERO;

        if (compareMonths) {

            previousIncome =
                    transactionRepository.getTotalIncome(
                            userId, previousStart, previousEnd);

            previousExpenses =
                    transactionRepository.getTotalExpenses(
                            userId, previousStart, previousEnd);

            if (previousIncome == null) previousIncome = BigDecimal.ZERO;
            if (previousExpenses == null) previousExpenses = BigDecimal.ZERO;

            previousSavings = previousIncome.subtract(previousExpenses);
        }

        // Current period category expenses

        List<Object[]> categories =
                transactionRepository.getCategoryExpenses(
                        userId, startDate, endDate);

        StringBuilder categoryData = new StringBuilder();

        for (Object[] category : categories) {

            String name = category[0].toString();

            BigDecimal amount =
                    new BigDecimal(category[1].toString());

            categoryData.append(name)
                    .append(": ₹")
                    .append(amount.toPlainString())
                    .append("\n");
        }

        if (categoryData.isEmpty()) {
            categoryData.append("No expense categories found.");
        }

        // Previous month category expenses

        List<Object[]> previousCategories =
                transactionRepository.getCategoryExpenses(
                        userId, previousStart, previousEnd);

        Map<String, BigDecimal> currentMap = new HashMap<>();
        Map<String, BigDecimal> previousMap = new HashMap<>();

        for (Object[] category : categories) {

            currentMap.put(
                    category[0].toString(),
                    new BigDecimal(category[1].toString())
            );
        }

        for (Object[] category : previousCategories) {

            previousMap.put(
                    category[0].toString(),
                    new BigDecimal(category[1].toString())
            );
        }

        // Top 3 spending categories

        StringBuilder topCategoriesInsight = new StringBuilder();

        List<Object[]> topCategories = categories.stream()
                .sorted((a, b) -> {

                    BigDecimal amountA =
                            new BigDecimal(a[1].toString());

                    BigDecimal amountB =
                            new BigDecimal(b[1].toString());

                    return amountB.compareTo(amountA);
                })
                .limit(3)
                .toList();

        if (topCategories.isEmpty()) {

            topCategoriesInsight.append(
                    "No spending recorded in this period.");

        } else {

            int rank = 1;

            for (Object[] category : topCategories) {

                BigDecimal amount =
                        new BigDecimal(category[1].toString());

                topCategoriesInsight
                        .append(rank++)
                        .append(". ")
                        .append(category[0])
                        .append(": ₹")
                        .append(amount.toPlainString())
                        .append("\n");
            }
        }

        String topThreeSection = topThreeCategories
                ? "TOP 3 SPENDING CATEGORIES:\n"
                  + topCategoriesInsight
                : "";

        // Highest spending category

        String highestCategoryInsight;

        if (!categories.isEmpty()) {

            Object[] highest = categories.stream()
                    .max((a, b) ->
                            new BigDecimal(a[1].toString())
                                    .compareTo(
                                            new BigDecimal(b[1].toString())))
                    .orElseThrow();

            highestCategoryInsight = """
                    Category: %s
                    Amount: ₹%s
                    """.formatted(
                    highest[0],
                    highest[1]
            );

        } else {

            highestCategoryInsight =
                    "No spending recorded in this period.";
        }

        // Category-wise month comparison

        String categoryComparisonData = "";

        if (compareMonths) {

            Set<String> allCategories = new TreeSet<>();

            allCategories.addAll(currentMap.keySet());
            allCategories.addAll(previousMap.keySet());

            StringBuilder comparisonBuilder = new StringBuilder();

            for (String category : allCategories) {

                BigDecimal currentAmount =
                        currentMap.getOrDefault(
                                category, BigDecimal.ZERO);

                BigDecimal previousAmount =
                        previousMap.getOrDefault(
                                category, BigDecimal.ZERO);

                BigDecimal difference =
                        currentAmount.subtract(previousAmount);

                String status;

                if (difference.compareTo(BigDecimal.ZERO) > 0) {
                    status = "INCREASED";
                } else if (difference.compareTo(BigDecimal.ZERO) < 0) {
                    status = "DECREASED";
                } else {
                    status = "UNCHANGED";
                }

                comparisonBuilder.append(category)
                        .append(" | Previous: ₹")
                        .append(previousAmount.toPlainString())
                        .append(" | Current: ₹")
                        .append(currentAmount.toPlainString())
                        .append(" | Difference: ₹")
                        .append(difference.abs().toPlainString())
                        .append(" | Status: ")
                        .append(status)
                        .append("\n");
            }

            if (comparisonBuilder.isEmpty()) {
                comparisonBuilder.append("No category expenses found.");
            }

            categoryComparisonData = comparisonBuilder.toString();
        }

        // Overall comparison

        String comparisonData = "";

        if (compareMonths) {

            BigDecimal expenseDifference =
                    totalExpenses.subtract(previousExpenses);

            String spendingStatus;

            if (expenseDifference.compareTo(BigDecimal.ZERO) > 0) {
                spendingStatus = "Expenses increased";
            } else if (expenseDifference.compareTo(BigDecimal.ZERO) < 0) {
                spendingStatus = "Expenses decreased";
            } else {
                spendingStatus = "Expenses remained the same";
            }

            comparisonData = """
                    PREVIOUS MONTH COMPARISON

                    Previous month income: ₹%s
                    Previous month expenses: ₹%s
                    Previous month savings: ₹%s

                    Current month expenses: ₹%s
                    Expense difference: ₹%s
                    Spending status: %s

                    CATEGORY-WISE COMPARISON:
                    %s
                    """.formatted(
                    previousIncome.toPlainString(),
                    previousExpenses.toPlainString(),
                    previousSavings.toPlainString(),
                    totalExpenses.toPlainString(),
                    expenseDifference.abs().toPlainString(),
                    spendingStatus,
                    categoryComparisonData
            );
        }

        // Unusual spending detection

        String unusualSpendingInsight = "";

        if (unusualSpending) {

            unusualSpendingInsight =
                    buildUnusualSpendingExplanation(
                            currentMap,
                            previousMap
                    );
        }

        // Financial data for AI

        String financialData = """
                Period: %s
                Start date: %s
                End date: %s

                Total income: ₹%s
                Total expenses: ₹%s
                Savings: ₹%s

                Expenses by category:
                %s

                HIGHEST SPENDING CATEGORY:
                %s

                %s

                %s

                %s
                """.formatted(
                period,
                startDate,
                endDate.minusDays(1),
                totalIncome.toPlainString(),
                totalExpenses.toPlainString(),
                savings.toPlainString(),
                categoryData,
                highestCategoryInsight,
                comparisonData,
                topThreeSection,
                unusualSpendingInsight
        );

        // AI explanation

        String aiExplanation;

        if (unusualSpending) {

            aiExplanation =
                    "I compared your current month's category expenses "
                            + "with the previous month's expenses. "
                            + "Here is the verified analysis:";

        } else {

            aiExplanation = chatClient.prompt()
                    .system("""
                            You are FinanceMe AI, a personal finance assistant.

                            Explain the verified financial information.

                            Rules:
                            - Never invent transaction data.
                            - Do not calculate or change financial amounts.
                            - Use only the supplied verified information.
                            - Do not claim a category is unusual unless
                              the supplied analysis marks it UNUSUAL INCREASE
                              or NEW SPENDING.
                            - Explain unusual spending in simple language.
                            - Mention previous and current amounts when
                              explaining an unusual increase.
                            - Explain percentage increases only when supplied.
                            - Do not describe NEW SPENDING as a percentage increase.
                            - For Top 3 questions, explain the supplied Top 3 list.
                            - For comparison questions, use supplied comparison data.
                            - Give practical budgeting suggestions.
                            - Do not guarantee investment returns.
                            """)
                    .user("""
                            User question:
                            %s

                            Verified financial information:
                            %s
                            """.formatted(message, financialData))
                    .call()
                    .content();
        }

        // Verified summary

        return """
                %s

                ------------------------------
                VERIFIED FINANCIAL SUMMARY
                ------------------------------

                Period: %s
                Total Income: ₹%s
                Total Expenses: ₹%s
                Savings: ₹%s

                Expenses by Category:
                %s

                HIGHEST SPENDING CATEGORY:
                %s

                %s

                %s

                %s
                """.formatted(
                aiExplanation,
                period,
                totalIncome.toPlainString(),
                totalExpenses.toPlainString(),
                savings.toPlainString(),
                categoryData,
                highestCategoryInsight,
                comparisonData,
                topThreeSection,
                unusualSpendingInsight
        );
    }

    // ==========================================
    // DASHBOARD AI INSIGHTS
    // ==========================================

    public AiInsightsResponse getInsights(String email, int selectedYear, int selectedMonth) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Long userId = user.getId();

        // Use the month and year selected in the dashboard
        YearMonth currentMonth = YearMonth.of(selectedYear, selectedMonth);
        YearMonth previousMonth = currentMonth.minusMonths(1);

        // Exclusive end dates: includes every day of each month

        LocalDate currentStart = currentMonth.atDay(1);
        LocalDate currentEnd = currentMonth.plusMonths(1).atDay(1);

        LocalDate previousStart = previousMonth.atDay(1);
        LocalDate previousEnd = currentMonth.atDay(1);

        // Financial totals

        BigDecimal income = transactionRepository.getTotalIncome(
                userId, currentStart, currentEnd);

        BigDecimal expenses = transactionRepository.getTotalExpenses(
                userId, currentStart, currentEnd);

        BigDecimal previousExpenses = transactionRepository.getTotalExpenses(
                userId, previousStart, previousEnd);

        if (income == null) income = BigDecimal.ZERO;
        if (expenses == null) expenses = BigDecimal.ZERO;
        if (previousExpenses == null) previousExpenses = BigDecimal.ZERO;

        BigDecimal savings = income.subtract(expenses);

        // Category-wise expenses from repository

        List<Object[]> currentResults =
                transactionRepository.getCategoryExpenses(
                        userId, currentStart, currentEnd);

        List<Object[]> previousResults =
                transactionRepository.getCategoryExpenses(
                        userId, previousStart, previousEnd);

        Map<String, BigDecimal> currentCategories = new HashMap<>();
        Map<String, BigDecimal> previousCategories = new HashMap<>();

        for (Object[] row : currentResults) {

            currentCategories.put(
                    row[0].toString(),
                    new BigDecimal(row[1].toString())
            );
        }

        for (Object[] row : previousResults) {

            previousCategories.put(
                    row[0].toString(),
                    new BigDecimal(row[1].toString())
            );
        }

        // Top 3 spending categories

        List<AiInsightsResponse.CategoryAmount> topCategories =
                currentCategories.entrySet()
                        .stream()
                        .sorted(Map.Entry.<String, BigDecimal>
                                comparingByValue().reversed())
                        .limit(3)
                        .map(entry ->
                                new AiInsightsResponse.CategoryAmount(
                                        entry.getKey(),
                                        entry.getValue()
                                ))
                        .toList();

        // Monthly category comparison

        Set<String> allCategories = new TreeSet<>();

        allCategories.addAll(currentCategories.keySet());
        allCategories.addAll(previousCategories.keySet());

        List<AiInsightsResponse.CategoryComparison> comparisons =
                new ArrayList<>();

        List<AiInsightsResponse.SpendingAlert> alerts =
                new ArrayList<>();

        for (String category : allCategories) {

            BigDecimal current = currentCategories.getOrDefault(
                    category, BigDecimal.ZERO);

            BigDecimal previous = previousCategories.getOrDefault(
                    category, BigDecimal.ZERO);

            BigDecimal difference = current.subtract(previous);

            String status;

            if (previous.compareTo(BigDecimal.ZERO) == 0
                    && current.compareTo(BigDecimal.ZERO) > 0) {

                status = "NEW SPENDING";

            } else if (difference.compareTo(BigDecimal.ZERO) > 0) {

                status = "INCREASED";

            } else if (difference.compareTo(BigDecimal.ZERO) < 0) {

                status = "DECREASED";

            } else {

                status = "UNCHANGED";
            }

            comparisons.add(
                    new AiInsightsResponse.CategoryComparison(
                            category,
                            previous,
                            current,
                            difference,
                            status
                    )
            );

            // Unusual spending: 50% or more increase

            if (previous.compareTo(BigDecimal.ZERO) == 0
                    && current.compareTo(BigDecimal.ZERO) > 0) {

                alerts.add(new AiInsightsResponse.SpendingAlert(
                        category,
                        previous,
                        current,
                        difference,
                        null,
                        "NEW SPENDING"
                ));

            } else if (previous.compareTo(BigDecimal.ZERO) > 0
                    && difference.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal percentage = difference
                        .multiply(BigDecimal.valueOf(100))
                        .divide(previous, 2, RoundingMode.HALF_UP);

                if (percentage.compareTo(UNUSUAL_THRESHOLD) >= 0) {

                    alerts.add(new AiInsightsResponse.SpendingAlert(
                            category,
                            previous,
                            current,
                            difference,
                            percentage,
                            "UNUSUAL INCREASE"
                    ));
                }
            }
        }

        // Overall monthly comparison

        BigDecimal expenseDifference =
                expenses.subtract(previousExpenses);

        String monthlyStatus;

        if (expenseDifference.compareTo(BigDecimal.ZERO) > 0) {

            monthlyStatus = "INCREASED";

        } else if (expenseDifference.compareTo(BigDecimal.ZERO) < 0) {

            monthlyStatus = "DECREASED";

        } else {

            monthlyStatus = "UNCHANGED";
        }

        AiInsightsResponse.MonthlyComparison monthlyComparison =
                new AiInsightsResponse.MonthlyComparison(
                        previousExpenses,
                        expenses,
                        expenseDifference,
                        monthlyStatus,
                        comparisons
                );

        // Final dashboard response

        return new AiInsightsResponse(
                currentMonth.toString(),
                income,
                expenses,
                savings,
                topCategories,
                monthlyComparison,
                alerts
        );
    }

    // ==========================================
    // UNUSUAL SPENDING EXPLANATION
    // ==========================================

    private String buildUnusualSpendingExplanation(
            Map<String, BigDecimal> currentMap,
            Map<String, BigDecimal> previousMap) {

        StringBuilder report = new StringBuilder();

        report.append("## Unusual Spending Analysis\n\n");

        int unusualCount = 0;
        int newSpendingCount = 0;

        for (String category : new TreeSet<>(currentMap.keySet())) {

            BigDecimal current = currentMap.get(category);

            BigDecimal previous = previousMap.getOrDefault(
                    category, BigDecimal.ZERO);

            if (current.compareTo(previous) <= 0) {
                continue;
            }

            if (previous.compareTo(BigDecimal.ZERO) == 0) {

                newSpendingCount++;

                report.append("**Category: ")
                        .append(category)
                        .append("**\n\n");

                report.append("Previous month: ₹0")
                        .append("\nCurrent month: ₹")
                        .append(current.toPlainString())
                        .append("\nStatus: NEW SPENDING")
                        .append("\nThere was no spending in this category ")
                        .append("last month. This is new spending, ")
                        .append("not a percentage increase.\n\n");

                continue;
            }

            BigDecimal increase = current.subtract(previous);

            BigDecimal percentage = increase
                    .multiply(new BigDecimal("100"))
                    .divide(
                            previous,
                            2,
                            RoundingMode.HALF_UP
                    );

            if (percentage.compareTo(UNUSUAL_THRESHOLD) >= 0) {

                unusualCount++;

                report.append("**Category: ")
                        .append(category)
                        .append("**\n\n");

                report.append("Previous month: ₹")
                        .append(previous.toPlainString())
                        .append("\nCurrent month: ₹")
                        .append(current.toPlainString())
                        .append("\nIncrease: ₹")
                        .append(increase.toPlainString())
                        .append("\nPercentage increase: ")
                        .append(percentage.toPlainString())
                        .append("%")
                        .append("\nStatus: UNUSUAL INCREASE")
                        .append("\n\n");
            }
        }

        if (unusualCount == 0 && newSpendingCount == 0) {

            report.append(
                    "No unusual spending increases detected."
            );

        } else {

            report.append("### Summary\n\n")
                    .append("Unusual increases: ")
                    .append(unusualCount)
                    .append("\nNew spending categories: ")
                    .append(newSpendingCount)
                    .append("\n\nReview these categories and check ")
                    .append("whether the additional expenses were planned.");
        }

        return report.toString();
    }

    public FinancialRecommendationResponse getFinancialRecommendations(
            String email,
            int selectedYear,
            int selectedMonth) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Long userId = user.getId();

        YearMonth currentMonth =
                YearMonth.of(selectedYear, selectedMonth);

        YearMonth previousMonth = currentMonth.minusMonths(1);

        LocalDate currentStart = currentMonth.atDay(1);
        LocalDate currentEnd = currentMonth.plusMonths(1).atDay(1);

        LocalDate previousStart = previousMonth.atDay(1);
        LocalDate previousEnd = currentMonth.atDay(1);

        // Current month financial data
        BigDecimal income = transactionRepository.getTotalIncome(
                userId, currentStart, currentEnd);

        BigDecimal expenses = transactionRepository.getTotalExpenses(
                userId, currentStart, currentEnd);

        BigDecimal previousExpenses = transactionRepository.getTotalExpenses(
                userId, previousStart, previousEnd);

        if (income == null) income = BigDecimal.ZERO;
        if (expenses == null) expenses = BigDecimal.ZERO;
        if (previousExpenses == null) previousExpenses = BigDecimal.ZERO;

        BigDecimal savings = income.subtract(expenses);

        // Current month category expenses
        List<Object[]> categories =
                transactionRepository.getCategoryExpenses(
                        userId, currentStart, currentEnd);

        StringBuilder categoryData = new StringBuilder();

        for (Object[] category : categories) {
            categoryData.append(category[0])
                    .append(": ₹")
                    .append(category[1])
                    .append("\n");
        }

        if (categoryData.isEmpty()) {
            categoryData.append("No category expenses recorded.");
        }

        // Previous month category expenses
        List<Object[]> previousCategories =
                transactionRepository.getCategoryExpenses(
                        userId, previousStart, previousEnd);

        StringBuilder previousCategoryData = new StringBuilder();

        for (Object[] category : previousCategories) {
            previousCategoryData.append(category[0])
                    .append(": ₹")
                    .append(category[1])
                    .append("\n");
        }

        if (previousCategoryData.isEmpty()) {
            previousCategoryData.append("No previous category expenses recorded.");
        }

        // Verified financial information
        String financialData = """
            Period: %s

            Current month income: ₹%s
            Current month expenses: ₹%s
            Current month savings: ₹%s

            Previous month expenses: ₹%s

            Current month category expenses:
            %s

            Previous month category expenses:
            %s
            """.formatted(
                currentMonth,
                income.toPlainString(),
                expenses.toPlainString(),
                savings.toPlainString(),
                previousExpenses.toPlainString(),
                categoryData,
                previousCategoryData
        );

        // Generate recommendations using Ollama
        String aiResponse = chatClient.prompt()
                .system("""
                    You are FinanceMe AI, a personal finance advisor.

                    Generate 4 to 5 practical financial recommendations.

                    Rules:
                    1. Use only the supplied financial information.
                    2. Never invent income, expenses or transactions.
                    3. Identify categories with high spending.
                    4. Suggest realistic ways to reduce unnecessary expenses.
                    5. Suggest a savings target only when income is positive.
                    6. If expenses exceed income, prioritize controlling expenses.
                    7. Compare current and previous month spending.
                    8. Never recommend guaranteed investment returns.
                    9. Keep each recommendation simple and actionable.
                    10. Return only recommendations, one per line.
                    11. Do not invent percentages or financial amounts.
                    """)
                .user("""
                    Generate personalized financial recommendations
                    using this verified financial data:

                    %s
                    """.formatted(financialData))
                .call()
                .content();

        // Convert AI response into a list
        List<String> recommendations = Arrays.stream(
                        aiResponse.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .map(line -> line.replaceAll("\\*\\*", ""))
                .map(line -> line.replaceFirst("^[-*•\\d.)\\s]+", "").trim())
                .filter(line -> !line.isBlank())
                .filter(line -> !line.equalsIgnoreCase("Financial Recommendations:"))
                .toList();

        return new FinancialRecommendationResponse(
                currentMonth.toString(),
                income,
                expenses,
                savings,
                recommendations
        );
    }

}
