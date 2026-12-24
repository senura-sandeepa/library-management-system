package com.librarymanagementsystem.service;

/** A loan or return was refused by a library rule. The message says which one. */
public class LoanRejectedException extends RuntimeException {

    public LoanRejectedException(String message) {
        super(message);
    }
}
