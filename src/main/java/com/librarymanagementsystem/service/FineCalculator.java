package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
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
        String memberType = resolveMemberType(loan.getMember());
        return loanRulesRegistry.rulesFor(memberType).fineStrategy().calculateFine(overdueDays);
    }

    private static String resolveMemberType(Member member) {
        if (member instanceof StudentMember) {
            return "STUDENT";
        }
        if (member instanceof GuestMember) {
            return "GUEST";
        }
        throw new IllegalArgumentException(
                "Unsupported member type: " + (member == null ? "null" : member.getClass().getSimpleName()));
    }
}
