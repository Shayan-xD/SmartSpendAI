package com.shayan.smart_spend.ai.prompt;

import com.shayan.smart_spend.entity.enumarated.CurrencyCode;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.api.response.ExpenseResponse;
import com.shayan.smart_spend.api.response.IncomeResponse;
import com.shayan.smart_spend.api.response.SavingGoalResponse;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

/**
 * Fixed replies built in code instead of by the response model.
 *
 * <p>Used for out-of-scope messages, greetings, thanks and confirmations of simple
 * create/update/delete actions. Every message exists in English ({@code en}) and
 * Roman Urdu ({@code roman_ur}); unknown languages fall back to English.</p>
 *
 * <p>This is a non-instantiable utility class; all members are {@code static}.</p>
 */
public final class AiReplyMessages {

    public static final String EN = "en";
    public static final String ROMAN_UR = "roman_ur";

    private AiReplyMessages() {
    }

    /**
     * Message table: key -> (language -> template). Templates use {@link String#format} arguments.
     */
    private static final Map<String, Map<String, String>> MESSAGES = Map.ofEntries(
            Map.entry("OUT_OF_SCOPE", Map.of(
                    EN, "I can only help with your finances in SmartSpend: expenses, income, budgets, saving goals and spending analysis.",
                    ROMAN_UR, "Main sirf SmartSpend mein aap ke finances mein madad kar sakta hoon: kharche, income, budget, saving goals aur spending analysis.")),
            Map.entry("GREETING", Map.of(
                    EN, "Hi! I can help with your expenses, income, budgets, saving goals and spending analysis.",
                    ROMAN_UR, "Assalam o Alaikum! Main aap ke kharche, income, budget, saving goals aur spending analysis mein madad kar sakta hoon.")),
            Map.entry("THANKS", Map.of(
                    EN, "You're welcome!",
                    ROMAN_UR, "Koi baat nahi!")),
            Map.entry("ACTION_FAILED", Map.of(
                    EN, "Sorry, something went wrong while handling that request. Please try again.",
                    ROMAN_UR, "Maazrat, yeh request process nahi ho saki. Dobara koshish karein.")),

            Map.entry("CREATE_EXPENSE", Map.of(
                    EN, "Done. Added expense of %s (%s).",
                    ROMAN_UR, "Ho gaya. %s ka kharcha (%s) add kar diya.")),
            Map.entry("UPDATE_EXPENSE", Map.of(
                    EN, "Done. Expense updated to %s (%s).",
                    ROMAN_UR, "Ho gaya. Kharcha update ho kar %s (%s) ho gaya.")),
            Map.entry("DELETE_EXPENSE", Map.of(
                    EN, "Done. Expense deleted.",
                    ROMAN_UR, "Ho gaya. Kharcha delete kar diya.")),

            Map.entry("CREATE_INCOME", Map.of(
                    EN, "Done. Added income of %s (%s).",
                    ROMAN_UR, "Ho gaya. %s ki income (%s) add kar di.")),
            Map.entry("UPDATE_INCOME", Map.of(
                    EN, "Done. Income updated to %s (%s).",
                    ROMAN_UR, "Ho gaya. Income update ho kar %s (%s) ho gayi.")),
            Map.entry("DELETE_INCOME", Map.of(
                    EN, "Done. Income deleted.",
                    ROMAN_UR, "Ho gaya. Income delete kar di.")),

            Map.entry("CREATE_BUDGET", Map.of(
                    EN, "Done. Set a %s budget of %s for %s.",
                    ROMAN_UR, "Ho gaya. %s ka budget %s set kar diya (%s).")),
            Map.entry("UPDATE_BUDGET", Map.of(
                    EN, "Done. %s budget is now %s for %s.",
                    ROMAN_UR, "Ho gaya. %s ka budget ab %s hai (%s).")),
            Map.entry("DELETE_BUDGET", Map.of(
                    EN, "Done. Budget deleted.",
                    ROMAN_UR, "Ho gaya. Budget delete kar diya.")),

            Map.entry("CREATE_SAVING_GOAL", Map.of(
                    EN, "Done. Created saving goal \"%s\" with a target of %s.",
                    ROMAN_UR, "Ho gaya. \"%s\" saving goal bana diya, target %s.")),
            Map.entry("UPDATE_SAVING_GOAL", Map.of(
                    EN, "Done. Saving goal \"%s\" updated: %s saved of %s.",
                    ROMAN_UR, "Ho gaya. \"%s\" saving goal update kar diya: %s jama, target %s.")),
            Map.entry("DELETE_SAVING_GOAL", Map.of(
                    EN, "Done. Saving goal deleted.",
                    ROMAN_UR, "Ho gaya. Saving goal delete kar diya."))
    );

    /**
     * Returns the message for a key in the given language.
     *
     * @param key      message key, e.g. "OUT_OF_SCOPE"
     * @param language "en" or "roman_ur"; anything else means English
     * @return the message, or {@code null} if the key is unknown
     */
    public static String get(String key, String language) {
        Map<String, String> byLanguage = MESSAGES.get(key);
        if (byLanguage == null) {
            return null;
        }
        return byLanguage.getOrDefault(normalizeLanguage(language), byLanguage.get(EN));
    }

    /**
     * Builds the confirmation for a successful create/update/delete action.
     *
     * @param action   upper-case action name
     * @param data     result data returned by the dispatcher
     * @param language "en" or "roman_ur"
     * @param currency currency the user wants amounts shown in
     * @return the confirmation, or {@code null} if the action is not a simple one
     *         (the response model writes the reply then)
     */
    public static String confirmation(String action, Object data, String language, CurrencyCode currency) {
        if (action.startsWith("DELETE_")) {
            return get(action, language);
        }
        String template = get(action, language);
        if (template == null) {
            return null;
        }
        return switch (data) {
            case ExpenseResponse e -> template.formatted(
                    money(e.amount(), currency), e.title() != null ? e.title() : e.categoryName());
            case IncomeResponse i -> template.formatted(money(i.amount(), currency), i.source());
            case BudgetResponse b -> template.formatted(
                    b.categoryName(), money(b.monthlyLimit(), currency), monthYear(b.month(), b.year()));
            case SavingGoalResponse g -> action.startsWith("CREATE_")
                    ? template.formatted(g.title(), money(g.targetAmount(), currency))
                    : template.formatted(g.title(), money(g.currentAmount(), currency), money(g.targetAmount(), currency));
            case null, default -> null;
        };
    }

    /**
     * Normalizes the extraction model's language value to "en" or "roman_ur".
     */
    public static String normalizeLanguage(String language) {
        return ROMAN_UR.equalsIgnoreCase(language == null ? null : language.trim()) ? ROMAN_UR : EN;
    }

    /**
     * Formats money as "Rs. 1,200", with the user's currency symbol (decimals only when not zero).
     */
    private static String money(BigDecimal amount, CurrencyCode currency) {
        if (amount == null) {
            return currency.getPrefix() + "0";
        }
        DecimalFormat format = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return currency.getPrefix() + format.format(amount);
    }

    /**
     * Formats a month and year as "October 2026".
     */
    private static String monthYear(Integer month, Integer year) {
        if (month == null || month < 1 || month > 12) {
            return String.valueOf(year);
        }
        return Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;
    }
}
