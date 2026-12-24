package com.librarymanagementsystem.database;

import java.sql.Connection;
import java.sql.SQLException;

/** Supplies database connections to persistence implementations. */
public interface ConnectionProvider {
    Connection openConnection() throws SQLException;
}
