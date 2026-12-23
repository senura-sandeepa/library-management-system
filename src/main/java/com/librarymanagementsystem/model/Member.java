package com.librarymanagementsystem.model;

public abstract class Member {
    protected String memberId;
    protected String name;
    protected String email;

    public Member(String memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public abstract void borrowBook(Book book);
}
