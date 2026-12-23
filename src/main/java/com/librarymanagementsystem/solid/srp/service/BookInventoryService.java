package com.librarymanagementsystem.solid.srp.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.solid.srp.repository.BookRepository;

import java.util.List;
import java.util.Optional;

/** Reason to change: how the library manages its stock of books. */
public class BookInventoryService {

    private final BookRepository books;

    public BookInventoryService(BookRepository books) {
        this.books = books;
    }

    public void addBook(Book book) {
        books.save(book);
    }

    public boolean removeBook(String isbn) {
        return books.deleteByIsbn(isbn);
    }

    public Optional<Book> findBook(String isbn) {
        return books.findByIsbn(isbn);
    }

    public List<Book> listBooks() {
        return books.findAll();
    }

    public void requireAvailable(Book book) {
        if (!book.isAvailable()) {
            throw new LoanRejectedException("Book is not available.");
        }
    }
}
