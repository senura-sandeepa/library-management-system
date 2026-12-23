package com.librarymanagementsystem.service;

import com.librarymanagementsystem.interfaces.ISearchable;
import com.librarymanagementsystem.model.CatalogItem;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class BookCatalog implements ISearchable {

    private final List<CatalogItem> items;

    public BookCatalog(List<? extends CatalogItem> items) {
        this.items = List.copyOf(items);
    }

    @Override
    public List<CatalogItem> searchByTitle(String title) {
        return search(CatalogItem::getTitle, title);
    }

    @Override
    public List<CatalogItem> searchByAuthor(String author) {
        return search(CatalogItem::getAuthor, author);
    }

    @Override
    public List<CatalogItem> searchByCategory(String category) {
        return search(CatalogItem::getCategory, category);
    }

    private List<CatalogItem> search(Function<CatalogItem, String> field, String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return items.stream()
                .filter(item -> field.apply(item) != null)
                .filter(item -> field.apply(item).toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }
}
