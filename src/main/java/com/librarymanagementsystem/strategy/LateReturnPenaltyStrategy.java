package com.librarymanagementsystem.strategy;

/** Extension: adds Rs. 100 to another rule after more than 7 overdue days. */
public class LateReturnPenaltyStrategy implements FineCalculationStrategy {
    private final FineCalculationStrategy base;

    public LateReturnPenaltyStrategy(FineCalculationStrategy base) {
        this.base = base;
    }

    @Override
    public double calculateFine(long overdueDays) {
        double fine = base.calculateFine(overdueDays);
        return overdueDays > 7 ? fine + 100.0 : fine;
    }
}
