package com.librarymanagementsystem.solid.srp;

import com.librarymanagementsystem.interfaces.LibraryOperations;

/** Runs the SRP version against the sample data in db/seed/seed_sample_data.sql. */
public class SrpMain {

    public static void main(String[] args) {
        LibraryOperations library = LibraryFacade.create();

        library.displayBooks();
        library.displayMembers();

        System.out.println("\n--- STUDENT BORROWS A BOOK ---");
        library.borrowBook("M001", "ISBN001");

        System.out.println("\n--- THE SAME BOOK IS REQUESTED AGAIN ---");
        library.borrowBook("M001", "ISBN001");

        System.out.println("\n--- GUEST TRIES TO BORROW ---");
        library.borrowBook("M002", "ISBN002");

        System.out.println("\n--- STUDENT RETURNS THE BOOK ---");
        System.out.println("Fine: " + library.calculateFine("M001", "ISBN001"));
        library.returnBook("M001", "ISBN001");

        library.generateLoanReport();
    }
}
