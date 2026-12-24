package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.repository.BookStore;
import com.librarymanagementsystem.repository.LoanStore;
import com.librarymanagementsystem.repository.MemberStore;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the loan rules with in-memory stand-ins, so no database is needed. */
class LoanServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private final Book book = new Book("ISBN001", "Clean Code", "Robert C. Martin");
    private final Map<String, Member> memberTable = Map.of(
            "M001", new StudentMember("M001", "Senura", "senura@example.com"),
            "M002", new GuestMember("M002", "John", "john@example.com"));
    private final List<Loan> loanTable = new ArrayList<>();

    private final LoanService service = new LoanService(
            new MemberStore() {
                @Override
                public void save(Member member) {
                }

                @Override
                public Optional<Member> findById(String id) {
                    return Optional.ofNullable(memberTable.get(id));
                }

                @Override
                public List<Member> findAll() {
                    return List.copyOf(memberTable.values());
                }
            },
            new BookInventoryService(new BookStore() {
                @Override
                public void save(Book ignored) {
                }

                @Override
                public boolean deleteByIsbn(String isbn) {
                    return false;
                }

                @Override
                public Optional<Book> findByIsbn(String isbn) {
                    return isbn.equals(book.getIsbn()) ? Optional.of(book) : Optional.empty();
                }

                @Override
                public List<Book> findAll() {
                    return List.of(book);
                }
            }),
            new MemberValidator(),
            new LoanStore() {
                @Override
                public void saveCheckout(Loan loan) {
                    loanTable.add(loan);
                }

                @Override
                public void saveReturn(Loan loan) {
                }

                @Override
                public List<Loan> findAll() {
                    return List.copyOf(loanTable);
                }

                @Override
                public Optional<Loan> findActive(String memberId, String isbn) {
                    return loanTable.stream()
                            .filter(loan -> loan.getReturnDate() == null)
                            .filter(loan -> loan.getMember().getMemberId().equals(memberId))
                            .filter(loan -> loan.getBook().getIsbn().equals(isbn))
                            .findFirst();
                }
            },
            Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC),
            LoanRulesRegistry.defaults());

    @Test
    void borrowCreatesAFourteenDayLoanAndUpdatesBookAvailability() {
        Loan loan = service.borrow("M001", "ISBN001");

        assertEquals(TODAY, loan.getBorrowDate());
        assertEquals(TODAY.plusDays(14), loan.getDueDate());
        assertFalse(book.isAvailable());
        assertEquals(List.of(loan), loanTable);
    }

    @Test
    void returnClosesTheLoanAndRestoresBookAvailability() {
        service.borrow("M001", "ISBN001");
        Loan loan = service.returnBook("M001", "ISBN001");

        assertEquals(TODAY, loan.getReturnDate());
        assertTrue(book.isAvailable());
        assertTrue(service.findActiveLoan("M001", "ISBN001").isEmpty());
    }

    @Test
    void refusedLoansAreNotSaved() {
        assertRejected("Member or book not found.", () -> service.borrow("M999", "ISBN001"));
        assertRejected("Member or book not found.", () -> service.borrow("M001", "ISBN999"));
        assertRejected("Member is not allowed to borrow books.",
                () -> service.borrow("M002", "ISBN001"));
        assertTrue(loanTable.isEmpty());
    }

    @Test
    void aBorrowedBookCannotBeBorrowedAgain() {
        service.borrow("M001", "ISBN001");
        assertRejected("Book is not available.", () -> service.borrow("M001", "ISBN001"));
        assertEquals(1, loanTable.size());
    }

    @Test
    void returningWithoutALoanIsRefused() {
        assertRejected("Active loan not found.", () -> service.returnBook("M001", "ISBN001"));
    }

    private static void assertRejected(String message, Runnable action) {
        assertEquals(message, assertThrows(LoanRejectedException.class, action::run).getMessage());
    }
}
