package com.librarymanagementsystem.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoanRulesTest {

    @Test
    void defaultsKeepOriginalRules() {
        LoanRules rules = LoanRulesRegistry.defaults().rulesFor("STUDENT");
        assertEquals(14, rules.loanPolicy().loanDays());
        assertEquals(150.0, rules.fineStrategy().calculateFine(3));
    }

    @Test
    void newTierIsAddedByRegistration() {
        LoanRulesRegistry registry = LoanRulesRegistry.defaults();
        registry.register("RESEARCHER", new LoanRules(new FixedDurationLoanPolicy(60),
                new LateReturnPenaltyStrategy(new StandardFineStrategy())));
        assertEquals(600.0, registry.rulesFor("RESEARCHER").fineStrategy().calculateFine(10));
    }
}
