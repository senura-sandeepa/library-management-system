package com.librarymanagementsystem.interfaces;

import com.librarymanagementsystem.model.Book;

public interface BookManagement {
    void addBook(Book book);

    void removeBook(String isbn);

    void displayBooks();
}
