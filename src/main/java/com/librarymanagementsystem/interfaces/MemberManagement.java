package com.librarymanagementsystem.interfaces;

import com.librarymanagementsystem.model.Member;

public interface MemberManagement {
    void registerMember(Member member);

    void displayMembers();
}
