package com.librarymanagementsystem.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;

import java.io.PrintStream;

/** Reason to change: the wording of the messages shown at the library desk. */
public class ReceiptPrinter implements ReceiptOutput {

    private final PrintStream out;

    public ReceiptPrinter(PrintStream out) {
        this.out = out;
    }

    @Override
    public void bookAdded(Book book) {
        out.println("Book added: " + book.getTitle());
    }

    @Override
    public void bookRemoved(boolean removed) {
        out.println(removed ? "Book removed." : "Book not found.");
    }

    @Override
    public void memberRegistered(Member member) {
        out.println("Member registered: " + member.getName());
    }

    @Override
    public void borrowed(Loan loan) {
        out.println("Book borrowed successfully.");
    }

    @Override
    public void returned(Loan loan) {
        out.println("Book returned successfully.");
    }

    @Override
    public void rejected(String reason) {
        out.println(reason);
    }

    @Override
    public void failed(String action, String reason) {
        out.println("Error " + action + ": " + reason);
    }

    @Override
    public void report(String text) {
        out.println(text);
    }
}
