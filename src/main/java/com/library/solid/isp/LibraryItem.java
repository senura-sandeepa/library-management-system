package com.library.solid.isp;

public abstract class LibraryItem implements IMetadataExportable {
    private final String id;
    private final String title;
    private final String author;
    private final String category;

    protected LibraryItem(String id, String title, String author, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }

    @Override
    public String exportMetadata() {
        return id + " | " + title + " | " + author + " | " + category;
    }
}
