
package com.financeme.api.Service;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class TransactionCategorizer {

    public String categorize(String description) {

        if (description == null || description.isBlank()) {
            return "OTHER";
        }

        String text = description.toUpperCase(Locale.ROOT);

        // Food
        if (containsAny(text,
                "SWIGGY", "ZOMATO", "RESTAURANT",
                "HOTEL", "CAFE", "FOOD", "DOMINOS",
                "PIZZA", "KFC", "BURGER")) {
            return "FOOD";
        }

        // Groceries
        if (containsAny(text,
                "GROCERY", "SUPERMARKET", "DMART",
                "RELIANCE FRESH", "BIGBASKET",
                "BLINKIT", "ZEPTO")) {
            return "GROCERIES";
        }

        // Shopping
        if (containsAny(text,
                "AMAZON", "FLIPKART", "MYNTRA",
                "SHOPPING", "AJIO")) {
            return "SHOPPING";
        }

        // Transport
        if (containsAny(text,
                "UBER", "OLA", "RAPIDO",
                "PETROL", "FUEL", "METRO",
                "IRCTC", "RAILWAY")) {
            return "TRANSPORT";
        }

        // Bills
        if (containsAny(text,
                "ELECTRICITY", "EB BILL", "TNEB",
                "AIRTEL", "JIO", "RECHARGE",
                "BROADBAND", "WATER BILL")) {
            return "BILLS";
        }

        // Entertainment
        if (containsAny(text,
                "NETFLIX", "SPOTIFY", "HOTSTAR",
                "BOOKMYSHOW", "CINEMA")) {
            return "ENTERTAINMENT";
        }

        // Healthcare
        if (containsAny(text,
                "HOSPITAL", "PHARMACY", "MEDICAL",
                "CLINIC", "APOLLO PHARMACY")) {
            return "HEALTH";
        }

        // Education
        if (containsAny(text,
                "COLLEGE", "SCHOOL", "TUITION",
                "COURSE", "EDUCATION")) {
            return "EDUCATION";
        }

        // Cash withdrawal
        if (containsAny(text,
                "ATM", "CASH WITHDRAWAL")) {
            return "ATM_WITHDRAWAL";
        }

        // Transfers need separate treatment
        if (containsAny(text,
                "SELF TRANSFER", "OWN ACCOUNT",
                "ACCOUNT TRANSFER")) {
            return "TRANSFER";
        }

        return "OTHER";
    }

    private boolean containsAny(String text, String... keywords) {

        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
    }
}
