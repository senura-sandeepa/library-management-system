package com.librarymanagementsystem.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import com.librarymanagementsystem.model.PhysicalBook;
import java.util.List;

class BookCatalogTest {
    private final BookCatalog catalog =
            new BookCatalog(
                    List.of(
                            new PhysicalBook("1", "Clean Code", "Martin", "Software"),
                            new PhysicalBook("2", null, null)));

    @Test
    void searchesEachFieldIgnoringCase() {
        assertEquals(1, catalog.searchByTitle("CLEAN").size());
        assertEquals(1, catalog.searchByAuthor("mar").size());
        assertEquals(1, catalog.searchByCategory("soft").size());
    }

    @Test
    void nullOrEmptyQueryReturnsNothing() {
        assertTrue(catalog.searchByTitle(null).isEmpty());
        assertTrue(catalog.searchByAuthor("").isEmpty());
        assertTrue(catalog.searchByCategory("  ").isEmpty());
    }
}
