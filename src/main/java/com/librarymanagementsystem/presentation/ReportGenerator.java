package com.librarymanagementsystem.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Reason to change: the layout of the lists and reports. Returns text and prints nothing. */
public class ReportGenerator {

    public String bookList(List<Book> books) {
        return report("BOOK LIST", books, book ->
                book.getIsbn() + " | " + book.getTitle() + " | " + book.getAuthor() + " | "
                        + (book.isAvailable() ? "Available" : "Borrowed"));
    }

    public String memberList(List<Member> members) {
        return report("MEMBER LIST", members, member ->
                member.getMemberId() + " | " + member.getName() + " | " + member.getEmail() + " | "
                        + resolveMemberType(member));
    }

    public String loanReport(List<Loan> loans) {
        return report("LOAN REPORT", loans, loan ->
                loan.getBook().getTitle() + " | " + loan.getMember().getName()
                        + " | Borrowed: " + loan.getBorrowDate()
                        + " | Due: " + loan.getDueDate()
                        + " | Returned: " + loan.getReturnDate());
    }

    private static String resolveMemberType(Member member) {
        if (member instanceof StudentMember) {
            return "STUDENT";
        }
        if (member instanceof GuestMember) {
            return "GUEST";
        }
        throw new IllegalArgumentException(
                "Unsupported member type: " + (member == null ? "null" : member.getClass().getSimpleName()));
    }

    private <T> String report(String heading, List<T> rows, Function<T, String> toLine) {
        return rows.stream()
                .map(row -> "\n" + toLine.apply(row))
                .collect(Collectors.joining("", "\n--- " + heading + " ---", ""));
    }
}
