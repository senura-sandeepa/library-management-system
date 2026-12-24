package com.librarymanagementsystem.model;

public class StudentMember extends Member {

    public StudentMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public void borrowBook(Book book) {
        if (book.isAvailable()) {
            book.setAvailable(false);
            System.out.println(name + " borrowed: " + book.getTitle());
        } else {
            System.out.println("Book is not available.");
        }
    }
}
