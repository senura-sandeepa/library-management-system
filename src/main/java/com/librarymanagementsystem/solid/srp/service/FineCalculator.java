package com.librarymanagementsystem.solid.srp.service;

import com.librarymanagementsystem.model.Loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Reason to change: the overdue fine rule. */
public class FineCalculator {

    // Fixed rate kept from LibraryManager. Member 2 (OCP) replaces it with strategies.
    private static final double FINE_PER_DAY = 50.0;

    public double calculate(Loan loan, LocalDate onDate) {
        long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), onDate);
        return overdueDays > 0 ? overdueDays * FINE_PER_DAY : 0.0;
    }
}
