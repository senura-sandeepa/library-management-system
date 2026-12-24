package com.librarymanagementsystem.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PhysicalBookTest {
    private final PhysicalBook book = new PhysicalBook("1", "Clean Code", "Martin");

    @Test
    void borrowAndReturn() {
        assertTrue(book.borrowItem("M1"));
        assertFalse(book.isAvailable());
        assertFalse(book.borrowItem("M2"));
        assertTrue(book.returnItem());
        assertTrue(book.isAvailable());
        assertFalse(book.returnItem());
    }

    @Test
    void reservationBlocksOthersAndRenewal() {
        book.borrowItem("M1");
        assertTrue(book.renewLoan());
        assertTrue(book.reserve("M2"));
        assertFalse(book.renewLoan());
        book.returnItem();
        assertFalse(book.borrowItem("M3"));
        assertTrue(book.borrowItem("M2"));
    }

    @Test
    void cancelReservationAndBarcode() {
        assertFalse(book.cancelReservation());
        book.reserve("M1");
        assertTrue(book.cancelReservation());
        assertEquals("BARCODE: 1", book.barcodeLabel());
    }
}
