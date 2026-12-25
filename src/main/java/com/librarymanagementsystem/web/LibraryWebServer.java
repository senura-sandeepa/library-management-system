package com.librarymanagementsystem.web;

import com.sun.net.httpserver.Filter;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.repository.MemberStore;
import com.librarymanagementsystem.service.BookInventoryService;
import com.librarymanagementsystem.service.FineCalculator;
import com.librarymanagementsystem.service.LoanRejectedException;
import com.librarymanagementsystem.service.LoanService;
import com.librarymanagementsystem.service.NotificationService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight embedded HTTP server exposing the Editorial Web UI and JSON REST endpoints
 * backed by the SOLID domain services.
 */
public class LibraryWebServer {

    private static final Pattern JSON_PAIR =
            Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|(true|false|null|-?\\d+(?:\\.\\d+)?))");

    private final HttpServer server;
    private final BookInventoryService inventory;
    private final MemberStore members;
    private final LoanService loanService;
    private final FineCalculator fineCalculator;
    private final NotificationService notifications;
    private final Clock clock;

    public LibraryWebServer(int port, BookInventoryService inventory, MemberStore members,
                            LoanService loanService, FineCalculator fineCalculator,
                            NotificationService notifications, Clock clock) throws IOException {
        this.inventory = inventory;
        this.members = members;
        this.loanService = loanService;
        this.fineCalculator = fineCalculator;
        this.notifications = notifications;
        this.clock = clock;

        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        registerRoutes();
    }

    private Filter createCorsFilter() {
        return new Filter() {
            @Override
            public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
                String allowedOrigin = System.getenv("FRONTEND_ORIGIN");

                if (allowedOrigin != null && !allowedOrigin.isBlank()) {
                    exchange.getResponseHeaders().set("Access-Control-Allow-Origin", allowedOrigin);
                    exchange.getResponseHeaders().set("Vary", "Origin");
                }

                exchange.getResponseHeaders().set(
                        "Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS"
                );
                exchange.getResponseHeaders().set(
                        "Access-Control-Allow-Headers", "Content-Type"
                );

                if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(204, -1);
                    return;
                }

                chain.doFilter(exchange);
            }

            @Override
            public String description() {
                return "CORS filter";
            }
        };
    }


    private void registerRoutes() {
        Filter corsFilter = createCorsFilter();

        server.createContext("/", this::handleIndex);

        server.createContext("/api/books", this::handleBooks)
                .getFilters().add(corsFilter);

        server.createContext("/api/members", this::handleMembers)
                .getFilters().add(corsFilter);

        server.createContext("/api/loans/borrow", this::handleBorrow)
                .getFilters().add(corsFilter);

        server.createContext("/api/loans/return", this::handleReturn)
                .getFilters().add(corsFilter);

        server.createContext("/api/loans", this::handleLoans)
                .getFilters().add(corsFilter);
    }

    public void start() {
        server.start();
    }

    public void stop(int delaySeconds) {
        server.stop(delaySeconds);
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String path = exchange.getRequestURI().getPath();
        if (!"/".equals(path) && !"/index.html".equals(path)) {
            sendJson(exchange, 404, "{\"error\":\"Not found\"}");
            return;
        }
        try (InputStream in = LibraryWebServer.class.getClassLoader().getResourceAsStream("web/index.html")) {
            if (in == null) {
                sendJson(exchange, 404, "{\"error\":\"UI template not found\"}");
                return;
            }
            byte[] html = in.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(html);
            }
        }
    }

    private void handleBooks(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        try {
            if ("GET".equals(method)) {
                List<Book> books = inventory.listBooks();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < books.size(); i++) {
                    if (i > 0) sb.append(",");
                    Book b = books.get(i);
                    sb.append("{\"isbn\":").append(jsonStr(b.getIsbn()))
                      .append(",\"title\":").append(jsonStr(b.getTitle()))
                      .append(",\"author\":").append(jsonStr(b.getAuthor()))
                      .append(",\"available\":").append(b.isAvailable()).append("}");
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
            } else if ("POST".equals(method)) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                String isbn = requireField(body, "isbn");
                String title = requireField(body, "title");
                String author = requireField(body, "author");
                Book book = new Book(isbn, title, author);
                inventory.addBook(book);
                sendJson(exchange, 201, "{\"message\":\"Book added\",\"isbn\":" + jsonStr(isbn) + "}");
            } else if ("DELETE".equals(method)) {
                String isbn = queryParam(exchange.getRequestURI().getRawQuery(), "isbn");
                if (isbn == null || isbn.isBlank()) {
                    sendJson(exchange, 400, "{\"error\":\"isbn query parameter is required\"}");
                    return;
                }
                boolean removed = inventory.removeBook(isbn);
                if (!removed) {
                    sendJson(exchange, 404, "{\"error\":\"Book not found\"}");
                    return;
                }
                sendJson(exchange, 200, "{\"message\":\"Book removed\"}");
            } else {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        }
    }

    private void handleMembers(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        try {
            if ("GET".equals(method)) {
                List<Member> list = members.findAll();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    Member m = list.get(i);
                    sb.append("{\"memberId\":").append(jsonStr(m.getMemberId()))
                      .append(",\"name\":").append(jsonStr(m.getName()))
                      .append(",\"email\":").append(jsonStr(m.getEmail()))
                      .append(",\"memberType\":").append(jsonStr(m.getMemberType()))
                      .append(",\"canBorrow\":").append(m.canBorrow()).append("}");
                }
                sb.append("]");
                sendJson(exchange, 200, sb.toString());
            } else if ("POST".equals(method)) {
                Map<String, String> body = parseFlatJson(readBody(exchange));
                String memberId = requireField(body, "memberId");
                String name = requireField(body, "name");
                String email = requireField(body, "email");
                String type = body.getOrDefault("memberType", "STUDENT").trim().toUpperCase();
                Member member = "GUEST".equals(type)
                        ? new GuestMember(memberId, name, email)
                        : new StudentMember(memberId, name, email);
                members.save(member);
                sendJson(exchange, 201, "{\"message\":\"Member registered\",\"memberId\":" + jsonStr(memberId) + "}");
            } else {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        }
    }

    private void handleLoans(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        try {
            List<Loan> list = loanService.listLoans();
            LocalDate today = LocalDate.now(clock);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(",");
                Loan l = list.get(i);
                double fine = l.getReturnDate() == null ? fineCalculator.calculate(l, today) : 0.0;
                sb.append("{\"isbn\":").append(jsonStr(l.getBook().getIsbn()))
                  .append(",\"bookTitle\":").append(jsonStr(l.getBook().getTitle()))
                  .append(",\"memberId\":").append(jsonStr(l.getMember().getMemberId()))
                  .append(",\"memberName\":").append(jsonStr(l.getMember().getName()))
                  .append(",\"memberType\":").append(jsonStr(l.getMember().getMemberType()))
                  .append(",\"borrowDate\":").append(jsonStr(l.getBorrowDate().toString()))
                  .append(",\"dueDate\":").append(jsonStr(l.getDueDate().toString()))
                  .append(",\"returnDate\":").append(l.getReturnDate() == null ? "null" : jsonStr(l.getReturnDate().toString()))
                  .append(",\"fine\":").append(fine).append("}");
            }
            sb.append("]");
            sendJson(exchange, 200, sb.toString());
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        }
    }

    private void handleBorrow(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        try {
            Map<String, String> body = parseFlatJson(readBody(exchange));
            String memberId = requireField(body, "memberId");
            String isbn = requireField(body, "isbn");
            Loan loan = loanService.borrow(memberId, isbn);
            notifications.sendBorrowNotification(loan.getMember(), loan.getBook());
            sendJson(exchange, 200, "{\"message\":\"Book borrowed successfully\",\"dueDate\":"
                    + jsonStr(loan.getDueDate().toString()) + "}");
        } catch (LoanRejectedException | IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        }
    }

    private void handleReturn(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        try {
            Map<String, String> body = parseFlatJson(readBody(exchange));
            String memberId = requireField(body, "memberId");
            String isbn = requireField(body, "isbn");
            Loan loan = loanService.returnBook(memberId, isbn);
            double fine = fineCalculator.calculate(loan, LocalDate.now(clock));
            sendJson(exchange, 200, "{\"message\":\"Book returned successfully\",\"fine\":" + fine + "}");
        } catch (LoanRejectedException | IllegalArgumentException e) {
            sendJson(exchange, 400, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"error\":" + jsonStr(e.getMessage()) + "}");
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String requireField(Map<String, String> body, String key) {
        String val = body.get(key);
        if (val == null || val.isBlank()) {
            throw new IllegalArgumentException(key + " is required");
        }
        return val.trim();
    }

    private static String queryParam(String rawQuery, String key) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                if (key.equals(k)) {
                    return URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    static Map<String, String> parseFlatJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) {
            return map;
        }
        Matcher matcher = JSON_PAIR.matcher(json);
        while (matcher.find()) {
            String key = matcher.group(1);
            String strVal = matcher.group(2);
            String rawVal = matcher.group(3);
            map.put(key, strVal != null ? unescape(strVal) : rawVal);
        }
        return map;
    }

    private static String unescape(String s) {
        return s.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }

    private static String jsonStr(String value) {
        if (value == null) {
            return "null";
        }
        String escaped = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }
}
