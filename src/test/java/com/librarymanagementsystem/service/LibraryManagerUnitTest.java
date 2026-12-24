package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.presentation.ReceiptPrinter;
import com.librarymanagementsystem.presentation.ReportGenerator;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.DataAccessException;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.MemberRepository;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit tests for LibraryManager coordinator error handling and notification dispatch. */
class LibraryManagerUnitTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC);

    @Test
    void borrowBookDispatchesNotificationAndPrintsSuccess() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Book book = new Book("ISBN001", "Clean Code", "Robert C. Martin");
        Member student = new StudentMember("M001", "Senura", "senura@example.com");
        Loan loan = new Loan(book, student, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15));

        final boolean[] notified = {false};
        EmailNotificationService notifications = new EmailNotificationService() {
            @Override
            public void sendBorrowNotification(Member m, Book b) {
                notified[0] = m.equals(student) && b.equals(book);
            }
        };

        LoanService loanService = new LoanService(
                new MemberRepository(),
                new BookInventoryService(new BookRepository()),
                new MemberValidator(),
                new LoanRepository(),
                FIXED_CLOCK) {
            @Override
            public Loan borrow(String memberId, String isbn) {
                return loan;
            }
        };

        LibraryManager manager = new LibraryManager(
                new BookInventoryService(new BookRepository()),
                new MemberRepository(),
                loanService,
                new FineCalculator(),
                notifications,
                new ReportGenerator(),
                new ReceiptPrinter(new PrintStream(output)),
                FIXED_CLOCK);

        manager.borrowBook("M001", "ISBN001");

        assertTrue(notified[0]);
        assertTrue(output.toString().contains("Book borrowed successfully."));
    }

    @Test
    void borrowBookPrintsRejectionReasonWhenLoanRejected() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LoanService rejectingService = new LoanService(
                new MemberRepository(),
                new BookInventoryService(new BookRepository()),
                new MemberValidator(),
                new LoanRepository(),
                FIXED_CLOCK) {
            @Override
            public Loan borrow(String memberId, String isbn) {
                throw new LoanRejectedException("Guest members are not allowed to borrow books.");
            }
        };

        LibraryManager manager = new LibraryManager(
                new BookInventoryService(new BookRepository()),
                new MemberRepository(),
                rejectingService,
                new FineCalculator(),
                new EmailNotificationService(),
                new ReportGenerator(),
                new ReceiptPrinter(new PrintStream(output)),
                FIXED_CLOCK);

        manager.borrowBook("M002", "ISBN001");

        assertEquals("Guest members are not allowed to borrow books.", output.toString().trim());
    }

    @Test
    void calculateFineReturnsZeroAndPrintsErrorOnDataAccessException() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LoanService failingService = new LoanService(
                new MemberRepository(),
                new BookInventoryService(new BookRepository()),
                new MemberValidator(),
                new LoanRepository(),
                FIXED_CLOCK) {
            @Override
            public Optional<Loan> findActiveLoan(String memberId, String isbn) {
                throw new DataAccessException(new SQLException("DB offline"));
            }
        };

        LibraryManager manager = new LibraryManager(
                new BookInventoryService(new BookRepository()),
                new MemberRepository(),
                failingService,
                new FineCalculator(),
                new EmailNotificationService(),
                new ReportGenerator(),
                new ReceiptPrinter(new PrintStream(output)),
                FIXED_CLOCK);

        double fine = manager.calculateFine("M001", "ISBN001");

        assertEquals(0.0, fine);
        assertTrue(output.toString().contains("Error calculating fine: DB offline"));
    }
}
