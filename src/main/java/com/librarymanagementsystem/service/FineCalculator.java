package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Reason to change: the overdue fine rule. */
public class FineCalculator {

    private final LoanRulesRegistry loanRulesRegistry;

    public FineCalculator() {
        this(LoanRulesRegistry.defaults());
    }

    public FineCalculator(LoanRulesRegistry loanRulesRegistry) {
        this.loanRulesRegistry = Objects.requireNonNull(loanRulesRegistry);
    }

    public double calculate(Loan loan, LocalDate onDate) {
        long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), onDate);
        String memberType = loan.getMember().getMemberType();
        return loanRulesRegistry.rulesFor(memberType).fineStrategy().calculateFine(overdueDays);
    }
}
