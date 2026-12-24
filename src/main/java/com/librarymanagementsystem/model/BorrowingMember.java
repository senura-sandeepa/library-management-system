package com.librarymanagementsystem.model;

/**
 * Subtype of Member for members permitted to borrow books.
 * Separating borrowing capability here preserves LSP for non-borrowing members.
 */
public abstract class BorrowingMember extends Member {

    public BorrowingMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public boolean canBorrow() {
        return true;
    }

    public boolean borrowBook(Book book) {
        if (book == null || !book.isAvailable()) {
            return false;
        }
        book.setAvailable(false);
        return true;
    }
}
