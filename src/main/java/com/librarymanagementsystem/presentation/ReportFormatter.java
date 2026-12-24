package com.librarymanagementsystem.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;

import java.util.List;

/** Formats library data as report text. */
public interface ReportFormatter {
    String bookList(List<Book> books);

    String memberList(List<Member> members);

    String loanReport(List<Loan> loans);
}
