package com.librarymanagementsystem.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PresentationTest {

    private final Book book = new Book("ISBN001", "Clean Code", "Robert C. Martin");

    @Test
    void bookListShowsAvailability() {
        book.setAvailable(false);
        assertEquals("\n--- BOOK LIST ---\nISBN001 | Clean Code | Robert C. Martin | Borrowed",
                new ReportGenerator().bookList(List.of(book)));
    }

    @Test
    void loanReportShowsDates() {
        Loan loan = new Loan(book, new StudentMember("M001", "Senura", "senura@example.com"),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15));
        assertEquals("\n--- LOAN REPORT ---\nClean Code | Senura | Borrowed: 2026-12-01"
                        + " | Due: 2026-12-15 | Returned: null",
                new ReportGenerator().loanReport(List.of(loan)));
    }

    @Test
    void memberListFormatsCustomMemberTypePolymorphically() {
        Member custom = new Member("M099", "Alex", "alex@example.com") {
            @Override
            public String getMemberType() {
                return "FACULTY";
            }
        };
        assertEquals("\n--- MEMBER LIST ---\nM099 | Alex | alex@example.com | FACULTY",
                new ReportGenerator().memberList(List.of(custom)));
    }

    @Test
    void memberListRejectsBlankMemberType() {
        Member custom = new Member("M099", "Alex", "alex@example.com") {
            @Override
            public String getMemberType() {
                return "";
            }
        };
        assertThrows(IllegalArgumentException.class,
                () -> new ReportGenerator().memberList(List.of(custom)));
    }

    @Test
    void printerWritesToTheGivenStream() {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        new ReceiptPrinter(new PrintStream(captured)).bookAdded(book);
        assertEquals("Book added: Clean Code", captured.toString().trim());
    }
}
