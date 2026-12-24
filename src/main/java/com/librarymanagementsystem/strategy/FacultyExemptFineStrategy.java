package com.librarymanagementsystem.strategy;

/** No fines. */
public class FacultyExemptFineStrategy implements FineCalculationStrategy {
    @Override
    public double calculateFine(long overdueDays) {
        return 0.0;
    }
}
