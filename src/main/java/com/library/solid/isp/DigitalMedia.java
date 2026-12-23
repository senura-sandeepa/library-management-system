package com.library.solid.isp;

public class DigitalMedia extends LibraryItem implements IDigitalAccess {
    public DigitalMedia(String id, String title, String author, String category) {
        super(id, title, author, category);
    }

    @Override
    public void download() {
        System.out.println("Downloading " + getTitle());
    }

    @Override
    public void stream() {
        System.out.println("Streaming " + getTitle());
    }
}
