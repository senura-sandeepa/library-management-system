package com.librarymanagementsystem.presentation;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Reason to change: the layout of the lists and reports. Returns text and prints nothing. */
public class ReportGenerator implements ReportFormatter {

    @Override
    public String bookList(List<Book> books) {
        return report("BOOK LIST", books, book ->
                book.getIsbn() + " | " + book.getTitle() + " | " + book.getAuthor() + " | "
                        + (book.isAvailable() ? "Available" : "Borrowed"));
    }

    @Override
    public String memberList(List<Member> members) {
        return report("MEMBER LIST", members, member ->
                member.getMemberId() + " | " + member.getName() + " | " + member.getEmail() + " | "
                        + requireMemberType(member));
    }

    @Override
    public String loanReport(List<Loan> loans) {
        return report("LOAN REPORT", loans, loan ->
                loan.getBook().getTitle() + " | " + loan.getMember().getName()
                        + " | Borrowed: " + loan.getBorrowDate()
                        + " | Due: " + loan.getDueDate()
                        + " | Returned: " + loan.getReturnDate());
    }

    private static String requireMemberType(Member member) {
        if (member == null || member.getMemberType() == null || member.getMemberType().isBlank()) {
            throw new IllegalArgumentException("Member type must not be blank.");
        }
        return member.getMemberType();
    }

    private <T> String report(String heading, List<T> rows, Function<T, String> toLine) {
        return rows.stream()
                .map(row -> "\n" + toLine.apply(row))
                .collect(Collectors.joining("", "\n--- " + heading + " ---", ""));
    }
}
