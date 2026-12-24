package com.librarymanagementsystem.service;

import com.librarymanagementsystem.ApplicationContainer;
import com.librarymanagementsystem.database.DatabaseConnection;
import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.strategy.FixedDurationLoanPolicy;
import com.librarymanagementsystem.strategy.FineCalculationStrategy;
import com.librarymanagementsystem.strategy.LoanRules;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;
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

    private LibraryOperations library;

    @BeforeEach
    void setUp() throws SQLException {
        library = new ApplicationContainer().createLibrary();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS books (
                        isbn VARCHAR(20) PRIMARY KEY,
                        title VARCHAR(150) NOT NULL,
                        author VARCHAR(100) NOT NULL,
                        available BOOLEAN DEFAULT TRUE
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS members (
                        member_id VARCHAR(20) PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        email VARCHAR(150) NOT NULL,
                        member_type VARCHAR(20) NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS loans (
                        loan_id INT AUTO_INCREMENT PRIMARY KEY,
                        isbn VARCHAR(20) NOT NULL,
                        member_id VARCHAR(20) NOT NULL,
                        borrow_date DATE NOT NULL,
                        due_date DATE NOT NULL,
                        return_date DATE,
                        FOREIGN KEY (isbn) REFERENCES books(isbn),
                        FOREIGN KEY (member_id) REFERENCES members(member_id)
                    )
                    """);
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


    @Test
    void injectedRegistryControlsLoanDurationAndFineCalculation() throws SQLException {
        LoanRulesRegistry customRegistry = LoanRulesRegistry.defaults();
        FineCalculationStrategy customFine = overdueDays -> Math.max(0, overdueDays) * 7.0;
        customRegistry.register("STUDENT", new LoanRules(
                new FixedDurationLoanPolicy(21), customFine));

        LibraryOperations customLibrary = new ApplicationContainer().createLibrary(customRegistry);
        customLibrary.addBook(new Book("OCP001", "Design Patterns", "GoF"));
        customLibrary.registerMember(
                new StudentMember("OCPM01", "Test Student", "ocp@example.com"));

        customLibrary.borrowBook("OCPM01", "OCP001");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "SELECT due_date FROM loans WHERE member_id = ? AND isbn = ?")) {
            ps.setString(1, "OCPM01");
            ps.setString(2, "OCP001");
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(LocalDate.now().plusDays(21),
                        rs.getDate("due_date").toLocalDate());
            }
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "UPDATE loans SET due_date = ? WHERE member_id = ? AND isbn = ?")) {
            ps.setDate(1, java.sql.Date.valueOf(LocalDate.now().minusDays(3)));
            ps.setString(2, "OCPM01");
            ps.setString(3, "OCP001");
            ps.executeUpdate();
        }

        assertEquals(21.0, customLibrary.calculateFine("OCPM01", "OCP001"));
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
