package com.librarymanagementsystem.model;

import com.librarymanagementsystem.interfaces.IBarcodePrintable;
import com.librarymanagementsystem.interfaces.IBorrowable;
import com.librarymanagementsystem.interfaces.IReservable;

public class PhysicalBook extends Book implements IBorrowable, IReservable, IBarcodePrintable {

    private final String category;
    private String borrowerId;
    private String reservedById;

    public PhysicalBook(String isbn, String title, String author) {
        this(isbn, title, author, null);
    }

    public PhysicalBook(String isbn, String title, String author, String category) {
        super(isbn, title, author);
        this.category = category;
    }

    @Override
    public String getCategory() {
        return category;
    }

    @Override
    public boolean borrowItem(String memberId) {
        boolean reservedByOther = reservedById != null && !reservedById.equals(memberId);
        if (memberId == null || !isAvailable() || reservedByOther) {
            return false;
        }
        borrowerId = memberId;
        reservedById = null;
        setAvailable(false);
        return true;
    }

    @Override
    public boolean returnItem() {
        if (isAvailable()) {
            return false;
        }
        borrowerId = null;
        setAvailable(true);
        return true;
    }

    @Override
    public boolean renewLoan() {
        return !isAvailable() && reservedById == null;
    }

    @Override
    public boolean reserve(String memberId) {
        if (memberId == null || reservedById != null || memberId.equals(borrowerId)) {
            return false;
        }
        reservedById = memberId;
        return true;
    }

    @Override
    public boolean cancelReservation() {
        boolean wasReserved = reservedById != null;
        reservedById = null;
        return wasReserved;
    }

    @Override
    public String barcodeLabel() {
        return "BARCODE: " + getIsbn();
    }
}
