package com.senura.interfaces;

import com.senura.model.Book;
import com.senura.model.Member;

public interface LibraryOperations {

    // Book management
    void addBook(Book book);
    void removeBook(String isbn);
    void displayBooks();

    // Member management
    void registerMember(Member member);
    void displayMembers();

    // Borrowing and returning
    void borrowBook(String memberId, String isbn);
    void returnBook(String memberId, String isbn);

    // Other operations
    double calculateFine(String memberId, String isbn);
    void sendNotification(Member member, Book book);
    void generateLoanReport();
}