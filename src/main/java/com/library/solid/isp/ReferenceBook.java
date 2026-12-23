package com.library.solid.isp;

public class ReferenceBook extends LibraryItem implements IBarcodePrintable {
    public ReferenceBook(String id, String title, String author, String category) {
        super(id, title, author, category);
    }

    @Override
    public void printBarcodeLabel() {
        System.out.println("BARCODE: " + getId());
    }
}
