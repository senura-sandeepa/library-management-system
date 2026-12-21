package com.senura;

import com.senura.model.*;
import com.senura.service.LibraryManager;

public class Main {

    public static void main(String[] args) {

        LibraryManager library = new LibraryManager();

        // Create books
        Book book1 = new Book(
                "ISBN001", "Clean Code", "Robert C. Martin"
        );

        Book book2 = new Book(
                "ISBN002", "Effective Java", "Joshua Bloch"
        );

        // Create members
        Member student = new StudentMember(
                "M001", "Senura", "senura@example.com"
        );

        Member guest = new GuestMember(
                "M002", "John", "john@example.com"
        );

        // Add books and members
        library.addBook(book1);
        library.addBook(book2);

        library.registerMember(student);
        library.registerMember(guest);

        // Display information
        library.displayBooks();
        library.displayMembers();

        // Borrow and return a book
        library.borrowBook("M001", "ISBN001");
        library.returnBook("M001", "ISBN001");

        // Generate loan report
        library.generateLoanReport();
    }
}