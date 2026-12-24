package com.librarymanagementsystem.interfaces;

import com.librarymanagementsystem.model.CatalogItem;
import java.util.List;

public interface ISearchable {
    List<CatalogItem> searchByTitle(String title);

    List<CatalogItem> searchByAuthor(String author);

    List<CatalogItem> searchByCategory(String category);
}
