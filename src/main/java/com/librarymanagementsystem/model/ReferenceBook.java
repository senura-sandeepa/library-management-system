package com.librarymanagementsystem.model;

import com.librarymanagementsystem.interfaces.IBarcodePrintable;

/** Library-use only, so it does not extend Book and cannot be passed to a borrow method. */
public class ReferenceBook implements CatalogItem, IBarcodePrintable {

    private final String isbn;
    private final String title;
    private final String author;
    private final String category;

    public ReferenceBook(String isbn, String title, String author, String category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getAuthor() {
        return author;
    }

    @Override
    public String getCategory() {
        return category;
    }

    @Override
    public String barcodeLabel() {
        return "BARCODE: " + isbn;
    }
}
