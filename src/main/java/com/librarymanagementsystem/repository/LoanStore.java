package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.model.Loan;

import java.util.List;
import java.util.Optional;

/** Persistence operations required by the loan service. */
public interface LoanStore {
    void saveCheckout(Loan loan);

    void saveReturn(Loan loan);

    Optional<Loan> findActive(String memberId, String isbn);

    List<Loan> findAll();
}
