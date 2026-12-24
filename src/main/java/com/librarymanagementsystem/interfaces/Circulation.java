package com.librarymanagementsystem.interfaces;

public interface Circulation {
    void borrowBook(String memberId, String isbn);

    void returnBook(String memberId, String isbn);
}
