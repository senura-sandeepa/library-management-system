package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.database.ConnectionProvider;
import com.librarymanagementsystem.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reason to change: how books are stored. */
public class BookRepository implements BookStore {

    private final ConnectionProvider connections;

    public BookRepository(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public void save(Book book) {
        String sql = "INSERT INTO books (isbn, title, author, available) VALUES (?, ?, ?, ?)";

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setBoolean(4, book.isAvailable());
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    /** @return true if a book was deleted, false if the ISBN was not found */
    @Override
    public boolean deleteByIsbn(String isbn) {
        String sql = "DELETE FROM books WHERE isbn = ?";

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);
            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT * FROM books";
        List<Book> books = new ArrayList<>();

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                books.add(mapRow(resultSet));
            }
            return books;

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    static Book mapRow(ResultSet resultSet) throws SQLException {
        Book book = new Book(
                resultSet.getString("isbn"),
                resultSet.getString("title"),
                resultSet.getString("author")
        );
        book.setAvailable(resultSet.getBoolean("available"));
        return book;
    }
}
