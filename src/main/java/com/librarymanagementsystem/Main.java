package com.librarymanagementsystem;

import com.librarymanagementsystem.interfaces.BookManagement;
import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.interfaces.LoanReporting;
import com.librarymanagementsystem.interfaces.MemberManagement;

public class Main {

    public static void main(String[] args) {
        LibraryOperations library = new ApplicationContainer().createLibrary();
        BookManagement books = library;
        MemberManagement members = library;
        LoanReporting reports = library;

        books.displayBooks();
        members.displayMembers();
        reports.generateLoanReport();
    }
}
