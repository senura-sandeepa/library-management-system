package com.library.solid.isp;

import java.util.List;
import java.util.function.Function;

public class BookCatalog implements ISearchable {
    private final List<LibraryItem> items;

    public BookCatalog(List<LibraryItem> items) {
        this.items = List.copyOf(items);
    }

    @Override
    public List<LibraryItem> searchByTitle(String title) {
        return search(LibraryItem::getTitle, title);
    }

    @Override
    public List<LibraryItem> searchByAuthor(String author) {
        return search(LibraryItem::getAuthor, author);
    }

    @Override
    public List<LibraryItem> searchByCategory(String category) {
        return search(LibraryItem::getCategory, category);
    }

    private List<LibraryItem> search(Function<LibraryItem, String> field, String text) {
        String needle = text.toLowerCase();
        return items.stream()
                .filter(i -> field.apply(i).toLowerCase().contains(needle))
                .toList();
    }
}
