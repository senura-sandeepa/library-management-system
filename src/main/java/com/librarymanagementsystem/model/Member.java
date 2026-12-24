package com.librarymanagementsystem.model;

/**
 * Base contract for all library members.
 * Non-borrowing members (e.g., GuestMember) are valid Member subtypes without
 * needing to throw UnsupportedOperationException for borrowing.
 */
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

    public abstract String getMemberType();

    public boolean canBorrow() {
        return false;
    }
}
