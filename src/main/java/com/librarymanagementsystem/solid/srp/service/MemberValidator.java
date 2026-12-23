package com.librarymanagementsystem.solid.srp.service;

import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Member;

/** Reason to change: the rules on who may borrow. */
public class MemberValidator {

    // The type check is left for Member 3 (LSP), who redesigns the Member hierarchy.
    public boolean canBorrow(Member member) {
        return !(member instanceof GuestMember);
    }

    public void requireCanBorrow(Member member) {
        if (!canBorrow(member)) {
            throw new LoanRejectedException("Guest members are not allowed to borrow books.");
        }
    }
}
