package com.librarymanagementsystem.strategy;

/** Half the standard rate. */
public class StudentDiscountFineStrategy implements FineCalculationStrategy {
    @Override
    public double calculateFine(long overdueDays) {
        return Math.max(0, overdueDays) * 25.0;
    }
}
