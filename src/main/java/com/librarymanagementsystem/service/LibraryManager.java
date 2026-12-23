package com.librarymanagementsystem.service;

import com.librarymanagementsystem.database.DatabaseConnection;
import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.model.*;
import com.librarymanagementsystem.strategy.LoanRules;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LibraryManager implements LibraryOperations {

    private final EmailNotificationService notificationService;
    private final LoanRulesRegistry loanRulesRegistry;

    /**
     * Creates a manager with the application's default loan and fine rules.
     */
    public LibraryManager(EmailNotificationService notificationService) {
        this(notificationService, LoanRulesRegistry.defaults());
    }

    /**
     * Constructor injection keeps loan and fine policies replaceable without
     * changing this service.
     */
    public LibraryManager(
            EmailNotificationService notificationService,
            LoanRulesRegistry loanRulesRegistry) {
        this.notificationService = notificationService;
        this.loanRulesRegistry = loanRulesRegistry;
    }

    // Book management
    @Override
    public void addBook(Book book) {

        String sql = "INSERT INTO books (isbn, title, author, available) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setBoolean(4, book.isAvailable());

            statement.executeUpdate();

            System.out.println("Book added: " + book.getTitle());

        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    @Override
    public void removeBook(String isbn) {

        String sql = "DELETE FROM books WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Book removed.");
            } else {
                System.out.println("Book not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error removing book: " + e.getMessage());
        }
    }

    @Override
    public void displayBooks() {

        String sql = "SELECT * FROM books";

        System.out.println("\n--- BOOK LIST ---");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String isbn = resultSet.getString("isbn");
                String title = resultSet.getString("title");
                String author = resultSet.getString("author");
                boolean available = resultSet.getBoolean("available");

                System.out.println(
                        isbn + " | " + title + " | " + author + " | "
                                + (available ? "Available" : "Borrowed")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error displaying books: " + e.getMessage());
        }
    }

    // Member management
    @Override
    public void registerMember(Member member) {

        String sql = "INSERT INTO members (member_id, name, email, member_type) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, member.getMemberId());
            statement.setString(2, member.getName());
            statement.setString(3, member.getEmail());

            String memberType = member instanceof StudentMember
                    ? "STUDENT" : "GUEST";

            statement.setString(4, memberType);

            statement.executeUpdate();

            System.out.println("Member registered: " + member.getName());

        } catch (SQLException e) {
            System.out.println("Error registering member: " + e.getMessage());
        }
    }

    @Override
    public void displayMembers() {

        String sql = "SELECT * FROM members";

        System.out.println("\n--- MEMBER LIST ---");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String memberId = resultSet.getString("member_id");
                String name = resultSet.getString("name");
                String email = resultSet.getString("email");
                String memberType = resultSet.getString("member_type");

                System.out.println(
                        memberId + " | " + name + " | "
                                + email + " | " + memberType
                );
            }

        } catch (SQLException e) {
            System.out.println("Error displaying members: " + e.getMessage());
        }
    }

    // Borrowing
    @Override
    public void borrowBook(String memberId, String isbn) {

        Member member = findMember(memberId);
        Book book = findBook(isbn);

        if (member == null || book == null) {
            System.out.println("Member or book not found.");
            return;
        }

        if (!book.isAvailable()) {
            System.out.println("Book is not available.");
            return;
        }

        String memberType = member instanceof StudentMember ? "STUDENT" : "GUEST";
        LoanRules loanRules = loanRulesRegistry.rulesFor(memberType);

        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(loanRules.loanPolicy().loanDays());

        String updateBookSQL =
                "UPDATE books SET available = false WHERE isbn = ?";

        String insertLoanSQL =
                "INSERT INTO loans (isbn, member_id, borrow_date, due_date) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (
                    PreparedStatement updateStatement =
                            connection.prepareStatement(updateBookSQL);

                    PreparedStatement loanStatement =
                            connection.prepareStatement(insertLoanSQL)
            ) {

                updateStatement.setString(1, isbn);
                updateStatement.executeUpdate();

                loanStatement.setString(1, isbn);
                loanStatement.setString(2, memberId);
                loanStatement.setDate(3, java.sql.Date.valueOf(borrowDate));
                loanStatement.setDate(4, java.sql.Date.valueOf(dueDate));

                loanStatement.executeUpdate();

                connection.commit();

                notificationService.sendBorrowNotification(member, book);

                System.out.println("Book borrowed successfully.");

            } catch (SQLException e) {

                connection.rollback();
                System.out.println("Error borrowing book: " + e.getMessage());

            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Returning
    @Override
    public void returnBook(String memberId, String isbn) {

        String findLoanSQL =
                "SELECT loan_id FROM loans WHERE member_id = ? AND isbn = ? AND return_date IS NULL";

        String updateLoanSQL =
                "UPDATE loans SET return_date = ? WHERE loan_id = ?";

        String updateBookSQL =
                "UPDATE books SET available = true WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (
                    PreparedStatement findStatement =
                            connection.prepareStatement(findLoanSQL)
            ) {

                findStatement.setString(1, memberId);
                findStatement.setString(2, isbn);

                ResultSet resultSet = findStatement.executeQuery();

                if (!resultSet.next()) {
                    System.out.println("Active loan not found.");
                    connection.rollback();
                    return;
                }

                int loanId = resultSet.getInt("loan_id");

                try (
                        PreparedStatement loanStatement =
                                connection.prepareStatement(updateLoanSQL);

                        PreparedStatement bookStatement =
                                connection.prepareStatement(updateBookSQL)
                ) {

                    loanStatement.setDate(
                            1, java.sql.Date.valueOf(LocalDate.now())
                    );
                    loanStatement.setInt(2, loanId);
                    loanStatement.executeUpdate();

                    bookStatement.setString(1, isbn);
                    bookStatement.executeUpdate();

                    connection.commit();

                    System.out.println("Book returned successfully.");
                }

            } catch (SQLException e) {
                connection.rollback();
                System.out.println("Error returning book: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Fine calculation
    @Override
    public double calculateFine(String memberId, String isbn) {

        String sql = """
            SELECT l.due_date, m.member_type
            FROM loans l
            JOIN members m ON m.member_id = l.member_id
            WHERE l.member_id = ?
            AND l.isbn = ?
            AND l.return_date IS NULL
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);
            statement.setString(2, isbn);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                LocalDate dueDate = resultSet.getDate("due_date").toLocalDate();

                long overdueDays = ChronoUnit.DAYS.between(
                        dueDate, LocalDate.now()
                );

                String memberType = resultSet.getString("member_type");
                LoanRules loanRules = loanRulesRegistry.rulesFor(memberType);
                return loanRules.fineStrategy().calculateFine(overdueDays);
            }

        } catch (SQLException e) {
            System.out.println("Error calculating fine: " + e.getMessage());
        }

        return 0.0;
    }

    // Notification
    @Override
    public void sendNotification(Member member, Book book) {
        notificationService.sendBorrowNotification(member, book);
    }

    // Loan report
    @Override
    public void generateLoanReport() {

        String sql = """
            SELECT
                b.title,
                m.name,
                l.borrow_date,
                l.due_date,
                l.return_date
            FROM loans l
            JOIN books b ON l.isbn = b.isbn
            JOIN members m ON l.member_id = m.member_id
            """;

        System.out.println("\n--- LOAN REPORT ---");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                System.out.println(
                        resultSet.getString("title")
                                + " | " + resultSet.getString("name")
                                + " | Borrowed: " + resultSet.getDate("borrow_date")
                                + " | Due: " + resultSet.getDate("due_date")
                                + " | Returned: " + resultSet.getDate("return_date")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error generating loan report: " + e.getMessage());
        }
    }

    // Helper methods
    private Member findMember(String memberId) {

        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                String id = resultSet.getString("member_id");
                String name = resultSet.getString("name");
                String email = resultSet.getString("email");
                String memberType = resultSet.getString("member_type");

                if (memberType.equals("STUDENT")) {
                    return new StudentMember(id, name, email);
                } else if (memberType.equals("GUEST")) {
                    return new GuestMember(id, name, email);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding member: " + e.getMessage());
        }

        return null;
    }

    private Book findBook(String isbn) {

        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                Book book = new Book(
                        resultSet.getString("isbn"),
                        resultSet.getString("title"),
                        resultSet.getString("author")
                );

                book.setAvailable(resultSet.getBoolean("available"));

                return book;
            }

        } catch (SQLException e) {
            System.out.println("Error finding book: " + e.getMessage());
        }

        return null;
    }
}