package com.librarymanagementsystem.model;

public interface CatalogItem {
    String getTitle();

    String getAuthor();

    default String getCategory() {
        return null;
    }
}
