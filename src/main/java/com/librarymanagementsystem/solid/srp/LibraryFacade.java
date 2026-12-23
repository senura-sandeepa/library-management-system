package com.librarymanagementsystem.solid.srp;

import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.service.EmailNotificationService;
import com.librarymanagementsystem.solid.srp.presentation.ReceiptPrinter;
import com.librarymanagementsystem.solid.srp.presentation.ReportGenerator;
import com.librarymanagementsystem.solid.srp.repository.BookRepository;
import com.librarymanagementsystem.solid.srp.repository.DataAccessException;
import com.librarymanagementsystem.solid.srp.repository.LoanRepository;
import com.librarymanagementsystem.solid.srp.repository.MemberRepository;
import com.librarymanagementsystem.solid.srp.service.BookInventoryService;
import com.librarymanagementsystem.solid.srp.service.FineCalculator;
import com.librarymanagementsystem.solid.srp.service.LoanRejectedException;
import com.librarymanagementsystem.solid.srp.service.LoanService;
import com.librarymanagementsystem.solid.srp.service.MemberValidator;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Reason to change: the order of the steps in a library operation.
 *
 * Takes the place of LibraryManager behind the same LibraryOperations interface. It holds
 * no SQL, no rules and no message text. It only passes work to the class responsible.
 */
public class LibraryFacade implements LibraryOperations {

    private final BookInventoryService inventory;
    private final MemberRepository members;
    private final LoanService loanService;
    private final FineCalculator fineCalculator;
    private final EmailNotificationService notifications;
    private final ReportGenerator reports;
    private final ReceiptPrinter printer;
    private final Clock clock;

    public LibraryFacade(BookInventoryService inventory, MemberRepository members,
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

    /** Builds the MySQL-backed version. Member 5 (DIP) moves this wiring to AppContainer. */
    public static LibraryFacade create() {
        Clock clock = Clock.systemDefaultZone();
        MemberRepository members = new MemberRepository();
        BookInventoryService inventory = new BookInventoryService(new BookRepository());
        LoanService loanService = new LoanService(
                members, inventory, new MemberValidator(), new LoanRepository(), clock);

        return new LibraryFacade(inventory, members, loanService, new FineCalculator(),
                new EmailNotificationService(), new ReportGenerator(),
                new ReceiptPrinter(System.out), clock);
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
