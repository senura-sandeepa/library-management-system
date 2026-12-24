package com.librarymanagementsystem.strategy;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Registry for member-specific loan and fine rules.
 * New member rules can be registered without changing LibraryManager.
 */
public class LoanRulesRegistry implements LoanRulesProvider {
    private final Map<String, LoanRules> rules = new HashMap<>();

    public void register(String memberType, LoanRules loanRules) {
        if (memberType == null || memberType.isBlank()) {
            throw new IllegalArgumentException("memberType must not be blank");
        }
        rules.put(memberType.trim().toUpperCase(), Objects.requireNonNull(loanRules));
    }

    @Override
    public LoanRules rulesFor(String memberType) {
        if (memberType == null) {
            throw new IllegalArgumentException("memberType must not be null");
        }
        LoanRules loanRules = rules.get(memberType.trim().toUpperCase());
        if (loanRules == null) {
            throw new IllegalArgumentException("No loan rules for member type: " + memberType);
        }
        return loanRules;
    }

    /**
     * Default rules preserve the application's original behaviour:
     * 14 borrowing days and Rs. 50 per overdue day.
     */
    public static LoanRulesRegistry defaults() {
        LoanRules standard = new LoanRules(
                new FixedDurationLoanPolicy(14),
                new StandardFineStrategy());
        LoanRulesRegistry registry = new LoanRulesRegistry();
        registry.register("STUDENT", standard);
        registry.register("GUEST", standard);
        return registry;
    }
}
