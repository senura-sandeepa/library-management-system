package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FineCalculatorTest {

    private static final LocalDate DUE = LocalDate.of(2026, 12, 15);

    private final FineCalculator calculator = new FineCalculator(LoanRulesRegistry.defaults());
    private final Loan loan = new Loan(
            new Book("ISBN001", "Clean Code", "Robert C. Martin"),
            new StudentMember("M001", "Senura", "senura@example.com"),
            DUE.minusDays(14), DUE);

    @Test
    void noFineOnTheDueDate() {
        assertEquals(0.0, calculator.calculate(loan, DUE));
    }

    @Test
    void fiftyForEachOverdueDay() {
        assertEquals(50.0, calculator.calculate(loan, DUE.plusDays(1)));
        assertEquals(150.0, calculator.calculate(loan, DUE.plusDays(3)));
    }
}
