package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.presentation.ReceiptPrinter;
import com.librarymanagementsystem.presentation.ReportGenerator;
import com.librarymanagementsystem.repository.BookStore;
import com.librarymanagementsystem.repository.DataAccessException;
import com.librarymanagementsystem.repository.LoanStore;
import com.librarymanagementsystem.repository.MemberStore;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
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
        NotificationService notifications = new NotificationService() {
            @Override
            public void sendBorrowNotification(Member m, Book b) {
                notified[0] = m.equals(student) && b.equals(book);
            }

            @Override
            public void sendReturnNotification(Member m, Book b) {
            }
        };

        LoanService loanService = new LoanService(
                emptyMembers(),
                new BookInventoryService(emptyBooks()),
                new MemberValidator(),
                emptyLoans(),
                FIXED_CLOCK, LoanRulesRegistry.defaults()) {
            @Override
            public Loan borrow(String memberId, String isbn) {
                return loan;
            }
        };

        LibraryManager manager = new LibraryManager(
                new BookInventoryService(emptyBooks()),
                emptyMembers(),
                loanService,
                new FineCalculator(LoanRulesRegistry.defaults()),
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
                emptyMembers(),
                new BookInventoryService(emptyBooks()),
                new MemberValidator(),
                emptyLoans(),
                FIXED_CLOCK, LoanRulesRegistry.defaults()) {
            @Override
            public Loan borrow(String memberId, String isbn) {
                throw new LoanRejectedException("Guest members are not allowed to borrow books.");
            }
        };

        LibraryManager manager = new LibraryManager(
                new BookInventoryService(emptyBooks()),
                emptyMembers(),
                rejectingService,
                new FineCalculator(LoanRulesRegistry.defaults()),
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
                emptyMembers(),
                new BookInventoryService(emptyBooks()),
                new MemberValidator(),
                emptyLoans(),
                FIXED_CLOCK, LoanRulesRegistry.defaults()) {
            @Override
            public Optional<Loan> findActiveLoan(String memberId, String isbn) {
                throw new DataAccessException(new SQLException("DB offline"));
            }
        };

        LibraryManager manager = new LibraryManager(
                new BookInventoryService(emptyBooks()),
                emptyMembers(),
                failingService,
                new FineCalculator(LoanRulesRegistry.defaults()),
                new EmailNotificationService(),
                new ReportGenerator(),
                new ReceiptPrinter(new PrintStream(output)),
                FIXED_CLOCK);

        double fine = manager.calculateFine("M001", "ISBN001");

        assertEquals(0.0, fine);
        assertTrue(output.toString().contains("Error calculating fine: DB offline"));
    }

    private static BookStore emptyBooks() {
        return new BookStore() {
            @Override
            public void save(Book book) {
            }

            @Override
            public boolean deleteByIsbn(String isbn) {
                return false;
            }

            @Override
            public Optional<Book> findByIsbn(String isbn) {
                return Optional.empty();
            }

            @Override
            public List<Book> findAll() {
                return List.of();
            }
        };
    }

    private static MemberStore emptyMembers() {
        return new MemberStore() {
            @Override
            public void save(Member member) {
            }

            @Override
            public Optional<Member> findById(String memberId) {
                return Optional.empty();
            }

            @Override
            public List<Member> findAll() {
                return List.of();
            }
        };
    }

    private static LoanStore emptyLoans() {
        return new LoanStore() {
            @Override
            public void saveCheckout(Loan loan) {
            }

            @Override
            public void saveReturn(Loan loan) {
            }

            @Override
            public Optional<Loan> findActive(String memberId, String isbn) {
                return Optional.empty();
            }

            @Override
            public List<Loan> findAll() {
                return List.of();
            }
        };
    }
}
