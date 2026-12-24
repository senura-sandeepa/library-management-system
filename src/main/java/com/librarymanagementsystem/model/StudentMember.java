package com.librarymanagementsystem.model;

public class StudentMember extends BorrowingMember {

    public StudentMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public String getMemberType() {
        return "STUDENT";
    }
}
