package com.library.solid.isp;

import java.util.List;

public interface ISearchable {
    List<LibraryItem> searchByTitle(String title);
    List<LibraryItem> searchByAuthor(String author);
    List<LibraryItem> searchByCategory(String category);
}
