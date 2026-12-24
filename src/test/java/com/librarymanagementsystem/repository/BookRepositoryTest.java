package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.database.ConnectionProvider;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookRepositoryTest {

    @Test
    void repositoryUsesInjectedConnectionProvider() {
        AtomicBoolean requested = new AtomicBoolean();
        ConnectionProvider connections = () -> {
            requested.set(true);
            throw new SQLException("database unavailable");
        };

        assertThrows(DataAccessException.class, () -> new BookRepository(connections).findAll());
        assertTrue(requested.get());
    }
}
