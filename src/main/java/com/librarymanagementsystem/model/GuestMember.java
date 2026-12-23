package com.librarymanagementsystem.model;

public class GuestMember extends Member {

    public GuestMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public void borrowBook(Book book) {
        throw new UnsupportedOperationException(
                "Guest members are not allowed to borrow books."
        );
    }
}
