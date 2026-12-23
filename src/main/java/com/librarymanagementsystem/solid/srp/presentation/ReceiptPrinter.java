package com.librarymanagementsystem.solid.srp.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;

import java.io.PrintStream;

/** Reason to change: the wording of the messages shown at the library desk. */
public class ReceiptPrinter {

    private final PrintStream out;

    public ReceiptPrinter(PrintStream out) {
        this.out = out;
    }

    public void bookAdded(Book book) {
        out.println("Book added: " + book.getTitle());
    }

    public void bookRemoved(boolean removed) {
        out.println(removed ? "Book removed." : "Book not found.");
    }

    public void memberRegistered(Member member) {
        out.println("Member registered: " + member.getName());
    }

    public void borrowed(Loan loan) {
        out.println("Book borrowed successfully.");
    }

    public void returned(Loan loan) {
        out.println("Book returned successfully.");
    }

    public void rejected(String reason) {
        out.println(reason);
    }

    public void failed(String action, String reason) {
        out.println("Error " + action + ": " + reason);
    }

    public void report(String text) {
        out.println(text);
    }
}
