package com.librarymanagementsystem.service;

import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.presentation.ReceiptPrinter;
import com.librarymanagementsystem.presentation.ReportGenerator;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.DataAccessException;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.MemberRepository;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Reason to change: the order of the steps in a library operation.
 *
 * Coordinates the library operations behind LibraryOperations. It holds
 * no SQL, no business rules and no message text, delegating each concern
 * to its dedicated service, repository or presentation class.
 */
public class LibraryManager implements LibraryOperations {

    private final BookInventoryService inventory;
    private final MemberRepository members;
    private final LoanService loanService;
    private final FineCalculator fineCalculator;
    private final EmailNotificationService notifications;
    private final ReportGenerator reports;
    private final ReceiptPrinter printer;
    private final Clock clock;

    /** Default MySQL-backed wiring; Member 5 (DIP) moves this wiring to AppContainer. */
    public LibraryManager(EmailNotificationService notificationService) {
        this(notificationService, LoanRulesRegistry.defaults());
    }

    /** Constructor injection keeps loan and fine policies replaceable without changing this coordinator. */
    public LibraryManager(EmailNotificationService notificationService, LoanRulesRegistry loanRulesRegistry) {
        this(
                Clock.systemDefaultZone(),
                new MemberRepository(),
                new BookInventoryService(new BookRepository()),
                new LoanRepository(),
                new MemberValidator(),
                new FineCalculator(loanRulesRegistry),
                notificationService,
                new ReportGenerator(),
                new ReceiptPrinter(System.out),
                loanRulesRegistry
        );
    }

    private LibraryManager(Clock clock, MemberRepository members, BookInventoryService inventory,
                           LoanRepository loanRepository, MemberValidator validator,
                           FineCalculator fineCalculator, EmailNotificationService notifications,
                           ReportGenerator reports, ReceiptPrinter printer,
                           LoanRulesRegistry loanRulesRegistry) {
        this(
                inventory,
                members,
                new LoanService(members, inventory, validator, loanRepository, clock, loanRulesRegistry),
                fineCalculator,
                notifications,
                reports,
                printer,
                clock
        );
    }

    public LibraryManager(BookInventoryService inventory, MemberRepository members,
                          LoanService loanService, FineCalculator fineCalculator,
                          EmailNotificationService notifications, ReportGenerator reports,
                          ReceiptPrinter printer, Clock clock) {
        this.inventory = inventory;
        this.members = members;
        this.loanService = loanService;
        this.fineCalculator = fineCalculator;
        this.notifications = notifications;
        this.reports = reports;
        this.printer = printer;
        this.clock = clock;
    }

    @Override
    public void addBook(Book book) {
        attempt("adding book", () -> {
            inventory.addBook(book);
            printer.bookAdded(book);
        });
    }

    @Override
    public void removeBook(String isbn) {
        attempt("removing book", () -> printer.bookRemoved(inventory.removeBook(isbn)));
    }

    @Override
    public void displayBooks() {
        attempt("displaying books", () -> printer.report(reports.bookList(inventory.listBooks())));
    }

    @Override
    public void registerMember(Member member) {
        attempt("registering member", () -> {
            members.save(member);
            printer.memberRegistered(member);
        });
    }

    @Override
    public void displayMembers() {
        attempt("displaying members", () -> printer.report(reports.memberList(members.findAll())));
    }

    @Override
    public void borrowBook(String memberId, String isbn) {
        attempt("borrowing book", () -> {
            Loan loan = loanService.borrow(memberId, isbn);
            notifications.sendBorrowNotification(loan.getMember(), loan.getBook());
            printer.borrowed(loan);
        });
    }

    @Override
    public void returnBook(String memberId, String isbn) {
        attempt("returning book", () -> printer.returned(loanService.returnBook(memberId, isbn)));
    }

    @Override
    public double calculateFine(String memberId, String isbn) {
        try {
            return loanService.findActiveLoan(memberId, isbn)
                    .map(loan -> fineCalculator.calculate(loan, LocalDate.now(clock)))
                    .orElse(0.0);
        } catch (DataAccessException e) {
            printer.failed("calculating fine", e.getMessage());
            return 0.0;
        }
    }

    @Override
    public void sendNotification(Member member, Book book) {
        notifications.sendBorrowNotification(member, book);
    }

    @Override
    public void generateLoanReport() {
        attempt("generating loan report", () -> printer.report(reports.loanReport(loanService.listLoans())));
    }

    private void attempt(String action, Runnable operation) {
        try {
            operation.run();
        } catch (LoanRejectedException e) {
            printer.rejected(e.getMessage());
        } catch (DataAccessException e) {
            printer.failed(action, e.getMessage());
        }
    }
}
