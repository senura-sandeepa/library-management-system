package com.librarymanagementsystem.service;

import com.librarymanagementsystem.database.DatabaseConnection;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryManagerTest {

    private LibraryManager library;

    @BeforeEach
    void setUp() throws SQLException {
        library = new LibraryManager(new EmailNotificationService());
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM loans");
            statement.executeUpdate("DELETE FROM books");
            statement.executeUpdate("DELETE FROM members");
        }
    }

    @Test
    void addBook_persistsAvailableBook() throws SQLException {
        Book book = new Book("ISBN001", "Clean Code", "Robert C. Martin");
        library.addBook(book);

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT title, author, available FROM books WHERE isbn = ?")) {
            ps.setString(1, "ISBN001");
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals("Clean Code", rs.getString("title"));
                assertEquals("Robert C. Martin", rs.getString("author"));
                assertTrue(rs.getBoolean("available"));
            }
        }
    }

    @Test
    void registerMember_persistsStudentAndGuest() throws SQLException {
        Member student = new StudentMember("M001", "Senura", "senura@example.com");
        Member guest = new GuestMember("M002", "John", "john@example.com");

        library.registerMember(student);
        library.registerMember(guest);

        assertEquals("STUDENT", fetchMemberType("M001"));
        assertEquals("GUEST", fetchMemberType("M002"));
    }

    @Test
    void borrowAndReturnBook_updatesAvailabilityAndLoan() throws SQLException {
        library.addBook(new Book("ISBN001", "Clean Code", "Robert C. Martin"));
        library.registerMember(new StudentMember("M001", "Senura", "senura@example.com"));

        library.borrowBook("M001", "ISBN001");
        assertFalse(isBookAvailable("ISBN001"));

        library.returnBook("M001", "ISBN001");
        assertTrue(isBookAvailable("ISBN001"));
    }

    @Test
    void calculateFine_returnsZeroWhenNotOverdueAndChargesWhenOverdue() throws SQLException {
        library.addBook(new Book("ISBN001", "Clean Code", "Robert C. Martin"));
        library.registerMember(new StudentMember("M001", "Senura", "senura@example.com"));
        library.borrowBook("M001", "ISBN001");

        assertEquals(0.0, library.calculateFine("M001", "ISBN001"));

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "UPDATE loans SET due_date = ? WHERE member_id = ? AND isbn = ? AND return_date IS NULL")) {
            ps.setDate(1, java.sql.Date.valueOf(LocalDate.now().minusDays(3)));
            ps.setString(2, "M001");
            ps.setString(3, "ISBN001");
            ps.executeUpdate();
        }

        assertEquals(150.0, library.calculateFine("M001", "ISBN001"));
    }

    @Test
    void removeBook_deletesUnloanedBook() throws SQLException {
        library.addBook(new Book("ISBN002", "Effective Java", "Joshua Bloch"));
        library.removeBook("ISBN002");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM books WHERE isbn = ?")) {
            ps.setString(1, "ISBN002");
            try (ResultSet rs = ps.executeQuery()) {
                assertFalse(rs.next());
            }
        }
    }

    private String fetchMemberType(String memberId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT member_type FROM members WHERE member_id = ?")) {
            ps.setString(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getString("member_type");
            }
        }
    }

    private boolean isBookAvailable(String isbn) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT available FROM books WHERE isbn = ?")) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getBoolean("available");
            }
        }
    }
}
