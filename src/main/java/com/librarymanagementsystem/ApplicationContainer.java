package com.librarymanagementsystem;

import com.librarymanagementsystem.database.ConnectionProvider;
import com.librarymanagementsystem.database.DatabaseConnection;
import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.presentation.ReceiptPrinter;
import com.librarymanagementsystem.presentation.ReportGenerator;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.MemberRepository;
import com.librarymanagementsystem.service.BookInventoryService;
import com.librarymanagementsystem.service.EmailNotificationService;
import com.librarymanagementsystem.service.FineCalculator;
import com.librarymanagementsystem.service.LibraryManager;
import com.librarymanagementsystem.service.LoanService;
import com.librarymanagementsystem.service.MemberValidator;
import com.librarymanagementsystem.strategy.LoanRulesProvider;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;

import java.time.Clock;

/** Builds the application's production object graph in one place. */
public final class ApplicationContainer {

    public LibraryOperations createLibrary() {
        return createLibrary(LoanRulesRegistry.defaults());
    }

    public LibraryOperations createLibrary(LoanRulesProvider loanRules) {
        ConnectionProvider connections = new DatabaseConnection();
        BookRepository books = new BookRepository(connections);
        MemberRepository members = new MemberRepository(connections);
        LoanRepository loans = new LoanRepository(connections);
        BookInventoryService inventory = new BookInventoryService(books);
        Clock clock = Clock.systemDefaultZone();
        LoanService loanService = new LoanService(
                members, inventory, new MemberValidator(), loans, clock, loanRules);

        return new LibraryManager(
                inventory,
                members,
                loanService,
                new FineCalculator(loanRules),
                new EmailNotificationService(),
                new ReportGenerator(),
                new ReceiptPrinter(System.out),
                clock);
    }
}
