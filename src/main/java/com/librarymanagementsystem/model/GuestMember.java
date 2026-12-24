package com.librarymanagementsystem.model;

public class GuestMember extends Member {

    public GuestMember(String memberId, String name, String email) {
        super(memberId, name, email);
    }

    @Override
    public String getMemberType() {
        return "GUEST";
    }
}
