package com.librarymanagementsystem;

import com.librarymanagementsystem.interfaces.BookManagement;
import com.librarymanagementsystem.interfaces.LoanReporting;
import com.librarymanagementsystem.interfaces.MemberManagement;
import com.librarymanagementsystem.service.EmailNotificationService;
import com.librarymanagementsystem.service.LibraryManager;

public class Main {

    public static void main(String[] args) {
        LibraryManager library = new LibraryManager(new EmailNotificationService());
        BookManagement books = library;
        MemberManagement members = library;
        LoanReporting reports = library;

        books.displayBooks();
        members.displayMembers();
        reports.generateLoanReport();
    }
}
