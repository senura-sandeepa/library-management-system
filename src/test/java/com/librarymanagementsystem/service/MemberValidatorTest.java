package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.StudentMember;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberValidatorTest {

    private final MemberValidator validator = new MemberValidator();

    @Test
    void studentMayBorrow() {
        assertDoesNotThrow(() -> validator.requireCanBorrow(
                new StudentMember("M001", "Senura", "senura@example.com")));
    }

    @Test
    void guestIsRefused() {
        assertThrows(LoanRejectedException.class, () -> validator.requireCanBorrow(
                new GuestMember("M002", "John", "john@example.com")));
    }
}
