package com.library.solid.isp;

import java.util.List;

public class IspDemo {
    public static void main(String[] args) {
        PhysicalBook book = new PhysicalBook("B001", "Clean Code", "Robert C. Martin", "Software Engineering");
        ReferenceBook ref = new ReferenceBook("B004", "The C Programming Language", "Brian Kernighan", "Reference Materials");
        DigitalMedia media = new DigitalMedia("D001", "Design Patterns Audio", "Gang of Four", "Computer Science");

        lend(book, "M001");
        book.renewLoan();
        book.returnItem();

        List.<IBarcodePrintable>of(book, ref).forEach(IBarcodePrintable::printBarcodeLabel);
        media.stream();

        ISearchable catalog = new BookCatalog(List.of(book, ref, media));
        catalog.searchByTitle("code").forEach(i -> System.out.println(i.exportMetadata()));
    }

    // Depends only on the contract it needs
    private static void lend(IBorrowable item, String memberId) {
        item.borrowItem(memberId);
    }
}
