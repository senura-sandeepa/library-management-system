package com.librarymanagementsystem.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies Liskov Substitution Principle across Member and BorrowingMember hierarchies. */
class MemberLspTest {

    @Test
    void allMemberSubtypesSubstituteSafelyWithoutExceptionsOrInstanceof() {
        Member student = new StudentMember("M001", "Senura", "senura@example.com");
        Member guest = new GuestMember("M002", "John", "john@example.com");
        Member suspended = new Member("M003", "Suspended", "suspended@example.com") {
            @Override
            public String getMemberType() {
                return "SUSPENDED";
            }
        };

        List<Member> members = List.of(student, guest, suspended);

        assertDoesNotThrow(() -> {
            for (Member member : members) {
                member.getMemberType();
                member.canBorrow();
            }
        });
        assertTrue(student.canBorrow());
        assertFalse(guest.canBorrow());
        assertFalse(suspended.canBorrow());
        assertEquals("STUDENT", student.getMemberType());
        assertEquals("GUEST", guest.getMemberType());
    }

    @Test
    void borrowingMembersSubstituteSafelyForBorrowingOperations() {
        Book first = new Book("ISBN001", "Clean Code", "Robert C. Martin");
        Book second = new Book("ISBN002", "Effective Java", "Joshua Bloch");

        BorrowingMember student = new StudentMember("M001", "Senura", "senura@example.com");
        BorrowingMember faculty = new BorrowingMember("M004", "Dr. Silva", "silva@example.com") {
            @Override
            public String getMemberType() {
                return "FACULTY";
            }
        };

        List<BorrowingMember> borrowers = List.of(student, faculty);
        assertTrue(borrowers.get(0).borrowBook(first));
        assertTrue(borrowers.get(1).borrowBook(second));
        assertFalse(first.isAvailable());
        assertFalse(second.isAvailable());
    }
}
