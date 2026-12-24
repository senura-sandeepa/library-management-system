package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.BorrowingMember;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberValidatorTest {

    private final MemberValidator validator = new MemberValidator();

    @Test
    void studentMayBorrow() {
        assertDoesNotThrow(() -> validator.requireCanBorrow(
                new StudentMember("M001", "Senura", "senura@example.com")));
    }

    @Test
    void customBorrowingMemberMayBorrowWithoutModifyingValidator() {
        Member faculty = new BorrowingMember("M003", "Dr. Silva", "silva@example.com") {
            @Override
            public String getMemberType() {
                return "FACULTY";
            }
        };
        assertTrue(validator.canBorrow(faculty));
        assertDoesNotThrow(() -> validator.requireCanBorrow(faculty));
    }

    @Test
    void guestAndNullAreRefused() {
        GuestMember guest = new GuestMember("M002", "John", "john@example.com");
        assertFalse(validator.canBorrow(guest));
        assertFalse(validator.canBorrow(null));
        assertThrows(LoanRejectedException.class, () -> validator.requireCanBorrow(guest));
        assertThrows(LoanRejectedException.class, () -> validator.requireCanBorrow(null));
    }
}
