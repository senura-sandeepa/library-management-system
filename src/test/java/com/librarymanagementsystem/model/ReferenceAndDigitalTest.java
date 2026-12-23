package com.librarymanagementsystem.model;

import static org.junit.jupiter.api.Assertions.*;

import com.librarymanagementsystem.interfaces.IBorrowable;
import org.junit.jupiter.api.Test;

class ReferenceAndDigitalTest {

    @Test
    void referenceBookPrintsBarcodeButIsNotBorrowable() {
        Object book = new ReferenceBook("2", "C", "Kernighan", "Reference");
        assertFalse(book instanceof IBorrowable);
        assertEquals("BARCODE: 2", ((ReferenceBook) book).barcodeLabel());
    }

    @Test
    void digitalMediaGivesDownloadAndStreamLinks() {
        DigitalMedia media = new DigitalMedia("T", "A", "CS", "lib/t");
        assertEquals("lib/t?mode=download", media.download());
        assertEquals("lib/t?mode=stream", media.stream());
    }
}
