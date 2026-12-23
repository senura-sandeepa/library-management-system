package com.librarymanagementsystem.strategy;

import java.util.HashMap;
import java.util.Map;

/** Maps a member type to its rules, so callers never branch on the type. */
public class LoanRulesRegistry {
    private final Map<String, LoanRules> rules = new HashMap<>();

    public void register(String memberType, LoanRules loanRules) {
        rules.put(memberType, loanRules);
    }

    public LoanRules rulesFor(String memberType) {
        LoanRules loanRules = rules.get(memberType);
        if (loanRules == null) {
            throw new IllegalArgumentException("No loan rules for member type: " + memberType);
        }
        return loanRules;
    }

    /** The rules the system had before refactoring: 14 days, Rs. 50 per day. */
    public static LoanRulesRegistry defaults() {
        LoanRules standard = new LoanRules(new FixedDurationLoanPolicy(14), new StandardFineStrategy());
        LoanRulesRegistry registry = new LoanRulesRegistry();
        registry.register("STUDENT", standard);
        registry.register("GUEST", standard);
        return registry;
    }
}
