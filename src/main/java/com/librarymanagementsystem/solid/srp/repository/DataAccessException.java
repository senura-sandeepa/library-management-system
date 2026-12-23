package com.librarymanagementsystem.solid.srp.repository;

/** Raised by the repositories so that callers never have to handle SQLException. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(Throwable cause) {
        super(cause.getMessage(), cause);
    }
}
