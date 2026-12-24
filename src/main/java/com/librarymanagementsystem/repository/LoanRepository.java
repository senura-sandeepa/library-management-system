package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.database.ConnectionProvider;
import com.librarymanagementsystem.model.Loan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reason to change: how loans are stored.
 *
 * A checkout or return touches the loans table and the book's available flag. Both
 * updates stay in one transaction here, so a failure can never save only half of it.
 */
public class LoanRepository implements LoanStore {

    private final ConnectionProvider connections;

    public LoanRepository(ConnectionProvider connections) {
        this.connections = connections;
    }

    private static final String SELECT_LOANS = """
            SELECT l.borrow_date, l.due_date, l.return_date,
                   b.isbn, b.title, b.author, b.available,
                   m.member_id, m.name, m.email, m.member_type
            FROM loans l
            JOIN books b ON l.isbn = b.isbn
            JOIN members m ON l.member_id = m.member_id
            """;

    @Override
    public void saveCheckout(Loan loan) {
        inTransaction(connection -> {
            try (PreparedStatement book = connection.prepareStatement(
                         "UPDATE books SET available = false WHERE isbn = ?");
                 PreparedStatement insert = connection.prepareStatement(
                         "INSERT INTO loans (isbn, member_id, borrow_date, due_date) VALUES (?, ?, ?, ?)")) {

                book.setString(1, loan.getBook().getIsbn());
                book.executeUpdate();

                insert.setString(1, loan.getBook().getIsbn());
                insert.setString(2, loan.getMember().getMemberId());
                insert.setDate(3, Date.valueOf(loan.getBorrowDate()));
                insert.setDate(4, Date.valueOf(loan.getDueDate()));
                insert.executeUpdate();
            }
        });
    }

    @Override
    public void saveReturn(Loan loan) {
        inTransaction(connection -> {
            try (PreparedStatement update = connection.prepareStatement(
                         "UPDATE loans SET return_date = ? "
                                 + "WHERE member_id = ? AND isbn = ? AND return_date IS NULL");
                 PreparedStatement book = connection.prepareStatement(
                         "UPDATE books SET available = true WHERE isbn = ?")) {

                update.setDate(1, Date.valueOf(loan.getReturnDate()));
                update.setString(2, loan.getMember().getMemberId());
                update.setString(3, loan.getBook().getIsbn());
                update.executeUpdate();

                book.setString(1, loan.getBook().getIsbn());
                book.executeUpdate();
            }
        });
    }

    @Override
    public Optional<Loan> findActive(String memberId, String isbn) {
        String sql = SELECT_LOANS
                + "WHERE l.member_id = ? AND l.isbn = ? AND l.return_date IS NULL";

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);
            statement.setString(2, isbn);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public List<Loan> findAll() {
        List<Loan> loans = new ArrayList<>();

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_LOANS);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(mapRow(resultSet));
            }
            return loans;

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    private static Loan mapRow(ResultSet resultSet) throws SQLException {
        Loan loan = new Loan(
                BookRepository.mapRow(resultSet),
                MemberRepository.mapRow(resultSet),
                resultSet.getDate("borrow_date").toLocalDate(),
                resultSet.getDate("due_date").toLocalDate()
        );
        Date returned = resultSet.getDate("return_date");
        if (returned != null) {
            loan.setReturnDate(returned.toLocalDate());
        }
        return loan;
    }

    private interface SqlWork {
        void run(Connection connection) throws SQLException;
    }

    private void inTransaction(SqlWork work) {
        try (Connection connection = connections.openConnection()) {
            connection.setAutoCommit(false);
            try {
                work.run(connection);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }
}
