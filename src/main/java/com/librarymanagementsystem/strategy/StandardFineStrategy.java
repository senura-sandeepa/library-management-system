package com.librarymanagementsystem.strategy;

/** Rs. 50 per overdue day: the system's original rule. */
public class StandardFineStrategy implements FineCalculationStrategy {
    @Override
    public double calculateFine(long overdueDays) {
        return Math.max(0, overdueDays) * 50.0;
    }
}
