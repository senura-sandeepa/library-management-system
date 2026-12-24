package com.librarymanagementsystem.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;

/** Output operations used by the library coordinator. */
public interface ReceiptOutput {
    void bookAdded(Book book);

    void bookRemoved(boolean removed);

    void memberRegistered(Member member);

    void borrowed(Loan loan);

    void returned(Loan loan);

    void rejected(String reason);

    void failed(String action, String reason);

    void report(String text);
}
