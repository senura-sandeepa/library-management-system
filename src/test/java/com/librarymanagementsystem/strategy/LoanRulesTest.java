package com.librarymanagementsystem.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoanRulesTest {

    @Test
    void defaultsPreserveOriginalLoanAndFineRules() {
        LoanRules rules = LoanRulesRegistry.defaults().rulesFor("STUDENT");
        assertEquals(14, rules.loanPolicy().loanDays());
        assertEquals(150.0, rules.fineStrategy().calculateFine(3));
    }

    @Test
    void guestUsesDefaultRules() {
        LoanRules rules = LoanRulesRegistry.defaults().rulesFor("GUEST");
        assertEquals(14, rules.loanPolicy().loanDays());
        assertEquals(100.0, rules.fineStrategy().calculateFine(2));
    }

    @Test
    void newlyRegisteredMemberTypeUsesItsOwnStrategies() {
        LoanRulesRegistry registry = LoanRulesRegistry.defaults();
        registry.register("RESEARCHER", new LoanRules(
                new FixedDurationLoanPolicy(30),
                new LateReturnPenaltyStrategy(new StandardFineStrategy())));

        LoanRules rules = registry.rulesFor("RESEARCHER");
        assertEquals(30, rules.loanPolicy().loanDays());
        assertEquals(600.0, rules.fineStrategy().calculateFine(10));
    }

    @Test
    void weekendPolicyCanBeAddedWithoutChangingLibraryManager() {
        LoanPolicy policy = new WeekendLoanPolicy(14);
        assertEquals(16, policy.loanDays());
    }

    @Test
    void studentDiscountStrategyCalculatesDiscountedFine() {
        assertEquals(75.0, new StudentDiscountFineStrategy().calculateFine(3));
    }

    @Test
    void facultyExemptStrategyCalculatesNoFine() {
        assertEquals(0.0, new FacultyExemptFineStrategy().calculateFine(10));
    }

    @Test
    void unknownMemberTypeFailsClearly() {
        assertThrows(IllegalArgumentException.class,
                () -> LoanRulesRegistry.defaults().rulesFor("UNKNOWN"));
    }
}
