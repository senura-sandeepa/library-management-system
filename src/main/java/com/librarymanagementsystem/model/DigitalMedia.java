package com.librarymanagementsystem.model;

import com.librarymanagementsystem.interfaces.IDigitalAccess;

public class DigitalMedia implements CatalogItem, IDigitalAccess {

    private final String title;
    private final String author;
    private final String category;
    private final String url;

    public DigitalMedia(String title, String author, String category, String url) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.url = url;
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
    public String download() {
        return url + "?mode=download";
    }

    @Override
    public String stream() {
        return url + "?mode=stream";
    }
}
