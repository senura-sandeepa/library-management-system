package com.librarymanagementsystem;

import com.librarymanagementsystem.interfaces.LibraryOperations;
import com.librarymanagementsystem.service.EmailNotificationService;
import com.librarymanagementsystem.service.LibraryManager;

public class Main {

    public static void main(String[] args) {
        LibraryOperations library = new LibraryManager(new EmailNotificationService());

        library.displayBooks();
        library.displayMembers();
        library.generateLoanReport();
    }
}
