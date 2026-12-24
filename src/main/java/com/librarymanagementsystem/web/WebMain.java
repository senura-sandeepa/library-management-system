package com.librarymanagementsystem.web;

import com.librarymanagementsystem.database.ConnectionProvider;
import com.librarymanagementsystem.database.DatabaseConnection;
import com.librarymanagementsystem.repository.BookRepository;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.MemberRepository;
import com.librarymanagementsystem.service.BookInventoryService;
import com.librarymanagementsystem.service.EmailNotificationService;
import com.librarymanagementsystem.service.FineCalculator;
import com.librarymanagementsystem.service.LoanService;
import com.librarymanagementsystem.service.MemberValidator;
import com.librarymanagementsystem.strategy.LoanRulesProvider;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;

import java.io.IOException;
import java.time.Clock;

/** Starts the embedded Editorial Web UI server for the Library Management System. */
public class WebMain {

    public static void main(String[] args) throws IOException {
        int port = resolvePort();
        ConnectionProvider connections = new DatabaseConnection();
        BookRepository books = new BookRepository(connections);
        MemberRepository members = new MemberRepository(connections);
        LoanRepository loans = new LoanRepository(connections);
        BookInventoryService inventory = new BookInventoryService(books);
        LoanRulesProvider loanRules = LoanRulesRegistry.defaults();
        Clock clock = Clock.systemDefaultZone();

        LoanService loanService = new LoanService(
                members, inventory, new MemberValidator(), loans, clock, loanRules);
        LibraryWebServer server = new LibraryWebServer(
                port,
                inventory,
                members,
                loanService,
                new FineCalculator(loanRules),
                new EmailNotificationService(),
                clock);

        server.start();
        System.out.println("Library Management System UI running at http://localhost:" + server.getPort());
    }

    private static int resolvePort() {
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            return Integer.parseInt(envPort);
        }
        return 8080;
    }
}
