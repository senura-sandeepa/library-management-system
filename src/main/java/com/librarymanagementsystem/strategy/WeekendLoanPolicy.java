package com.librarymanagementsystem.strategy;

/**
 * Example extension policy that grants a two-day weekend allowance.
 * It demonstrates adding a new policy without modifying LibraryManager.
 */
public class WeekendLoanPolicy implements LoanPolicy {
    private final int standardDays;

    public WeekendLoanPolicy(int standardDays) {
        if (standardDays <= 0) {
            throw new IllegalArgumentException("standardDays must be positive");
        }
        this.standardDays = standardDays;
    }

    @Override
    public int loanDays() {
        return standardDays + 2;
    }
}
