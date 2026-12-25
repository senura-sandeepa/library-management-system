package com.librarymanagementsystem.web;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.repository.BookStore;
import com.librarymanagementsystem.repository.LoanStore;
import com.librarymanagementsystem.repository.MemberStore;
import com.librarymanagementsystem.service.BookInventoryService;
import com.librarymanagementsystem.service.FineCalculator;
import com.librarymanagementsystem.service.LoanService;
import com.librarymanagementsystem.service.MemberValidator;
import com.librarymanagementsystem.service.NotificationService;
import com.librarymanagementsystem.strategy.LoanRulesProvider;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryWebServerTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-24T10:00:00Z"), ZoneOffset.UTC);

    private LibraryWebServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        Map<String, Book> books = new LinkedHashMap<>();
        Map<String, Member> members = new LinkedHashMap<>();
        List<Loan> loans = new ArrayList<>();

        BookStore bookStore = new BookStore() {
            @Override
            public void save(Book book) {
                books.put(book.getIsbn(), book);
            }

            @Override
            public boolean deleteByIsbn(String isbn) {
                return books.remove(isbn) != null;
            }

            @Override
            public Optional<Book> findByIsbn(String isbn) {
                return Optional.ofNullable(books.get(isbn));
            }

            @Override
            public List<Book> findAll() {
                return List.copyOf(books.values());
            }
        };

        MemberStore memberStore = new MemberStore() {
            @Override
            public void save(Member member) {
                members.put(member.getMemberId(), member);
            }

            @Override
            public Optional<Member> findById(String memberId) {
                return Optional.ofNullable(members.get(memberId));
            }

            @Override
            public List<Member> findAll() {
                return List.copyOf(members.values());
            }
        };

        LoanStore loanStore = new LoanStore() {
            @Override
            public void saveCheckout(Loan loan) {
                loans.add(loan);
            }

            @Override
            public void saveReturn(Loan loan) {
            }

            @Override
            public Optional<Loan> findActive(String memberId, String isbn) {
                return loans.stream()
                        .filter(l -> l.getReturnDate() == null)
                        .filter(l -> l.getMember().getMemberId().equals(memberId))
                        .filter(l -> l.getBook().getIsbn().equals(isbn))
                        .findFirst();
            }

            @Override
            public List<Loan> findAll() {
                return List.copyOf(loans);
            }
        };

        BookInventoryService inventory = new BookInventoryService(bookStore);
        LoanRulesProvider rules = LoanRulesRegistry.defaults();
        LoanService loanService = new LoanService(
                memberStore, inventory, new MemberValidator(), loanStore, FIXED_CLOCK, rules);
        NotificationService notifications = new NotificationService() {
            @Override
            public void sendBorrowNotification(Member member, Book book) {
            }

            @Override
            public void sendReturnNotification(Member member, Book book) {
            }
        };

        server = new LibraryWebServer(
                0, inventory, memberStore, loanService, new FineCalculator(rules), notifications, FIXED_CLOCK);
        server.start();
        baseUrl = "http://localhost:" + server.getPort();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void servesLibraryUiHtmlAtRoot() throws Exception {
        HttpResponse<String> res = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, res.statusCode());
        assertTrue(res.body().contains("Library Management System"));
    }

    @Test
    void supportsAddingBooksRegisteringMembersAndBorrowReturnFlow() throws Exception {
        HttpResponse<String> addBook = post("/api/books",
                "{\"isbn\":\"ISBN001\",\"title\":\"Clean Code\",\"author\":\"Robert C. Martin\"}");
        assertEquals(201, addBook.statusCode());

        HttpResponse<String> addStudent = post("/api/members",
                "{\"memberId\":\"M001\",\"name\":\"Senura\",\"email\":\"senura@example.com\",\"memberType\":\"STUDENT\"}");
        assertEquals(201, addStudent.statusCode());

        HttpResponse<String> addGuest = post("/api/members",
                "{\"memberId\":\"M002\",\"name\":\"John\",\"email\":\"john@example.com\",\"memberType\":\"GUEST\"}");
        assertEquals(201, addGuest.statusCode());

        HttpResponse<String> guestBorrow = post("/api/loans/borrow",
                "{\"memberId\":\"M002\",\"isbn\":\"ISBN001\"}");
        assertEquals(400, guestBorrow.statusCode());

        HttpResponse<String> studentBorrow = post("/api/loans/borrow",
                "{\"memberId\":\"M001\",\"isbn\":\"ISBN001\"}");
        assertEquals(200, studentBorrow.statusCode());
        assertTrue(studentBorrow.body().contains("2027-01-07"));

        HttpResponse<String> returnRes = post("/api/loans/return",
                "{\"memberId\":\"M001\",\"isbn\":\"ISBN001\"}");
        assertEquals(200, returnRes.statusCode());
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(req, HttpResponse.BodyHandlers.ofString());
    }
}
