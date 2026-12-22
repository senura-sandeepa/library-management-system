package com.librarymanagementsystem.solid.srp;

import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.solid.srp.service.LoanRejectedException;
import com.librarymanagementsystem.solid.srp.service.MemberValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
