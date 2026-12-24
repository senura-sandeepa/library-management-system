package com.librarymanagementsystem.strategy;

public class FixedDurationLoanPolicy implements LoanPolicy {
    private final int days;

    public FixedDurationLoanPolicy(int days) {
        this.days = days;
    }

    @Override
    public int loanDays() {
        return days;
    }
}
