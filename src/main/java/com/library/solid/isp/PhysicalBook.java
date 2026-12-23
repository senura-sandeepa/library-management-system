package com.library.solid.isp;

public class PhysicalBook extends LibraryItem
        implements IBorrowable, IReservable, IBarcodePrintable {
    private String borrowerId;
    private String reservedById;

    public PhysicalBook(String id, String title, String author, String category) {
        super(id, title, author, category);
    }

    @Override
    public void borrowItem(String memberId) {
        if (borrowerId != null || (reservedById != null && !reservedById.equals(memberId))) {
            System.out.println(getTitle() + " is not available for " + memberId);
            return;
        }
        borrowerId = memberId;
        reservedById = null;
        System.out.println(getTitle() + " borrowed by " + memberId);
    }

    @Override
    public void returnItem() {
        borrowerId = null;
        System.out.println(getTitle() + " returned");
    }

    @Override
    public void renewLoan() {
        boolean allowed = borrowerId != null && reservedById == null;
        System.out.println(getTitle() + (allowed ? " renewed" : " cannot be renewed"));
    }

    @Override
    public void reserve(String memberId) {
        if (reservedById != null) {
            System.out.println(getTitle() + " is already reserved");
            return;
        }
        reservedById = memberId;
        System.out.println(getTitle() + " reserved by " + memberId);
    }

    @Override
    public void cancelReservation() {
        reservedById = null;
        System.out.println("Reservation cancelled: " + getTitle());
    }

    @Override
    public void printBarcodeLabel() {
        System.out.println("BARCODE: " + getId());
    }
}
