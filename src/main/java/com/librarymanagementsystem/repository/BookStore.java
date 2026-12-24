package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.model.Book;

import java.util.List;
import java.util.Optional;

/** Persistence operations required by book inventory and circulation services. */
public interface BookStore {
    void save(Book book);

    boolean deleteByIsbn(String isbn);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();
}
