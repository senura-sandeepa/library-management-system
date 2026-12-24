package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Member;

/** Reason to change: the rules on who may borrow. */
public class MemberValidator {

    public boolean canBorrow(Member member) {
        return member != null && member.canBorrow();
    }

    public void requireCanBorrow(Member member) {
        if (!canBorrow(member)) {
            throw new LoanRejectedException("Member is not allowed to borrow books.");
        }
    }
}
