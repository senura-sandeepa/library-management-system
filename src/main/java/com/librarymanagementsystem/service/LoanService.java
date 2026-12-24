package com.librarymanagementsystem.service;

import com.librarymanagementsystem.model.Book;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Loan;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;
import com.librarymanagementsystem.repository.LoanRepository;
import com.librarymanagementsystem.repository.MemberRepository;
import com.librarymanagementsystem.strategy.LoanRulesRegistry;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Reason to change: how a loan moves from borrowed to returned. */
public class LoanService {

    private final MemberRepository members;
    private final BookInventoryService inventory;
    private final MemberValidator memberValidator;
    private final LoanRepository loans;
    private final Clock clock;
    private final LoanRulesRegistry loanRulesRegistry;

    public LoanService(MemberRepository members, BookInventoryService inventory,
                       MemberValidator memberValidator, LoanRepository loans, Clock clock) {
        this(members, inventory, memberValidator, loans, clock, LoanRulesRegistry.defaults());
    }

    public LoanService(MemberRepository members, BookInventoryService inventory,
                       MemberValidator memberValidator, LoanRepository loans,
                       Clock clock, LoanRulesRegistry loanRulesRegistry) {
        this.members = members;
        this.inventory = inventory;
        this.memberValidator = memberValidator;
        this.loans = loans;
        this.clock = clock;
        this.loanRulesRegistry = Objects.requireNonNull(loanRulesRegistry);
    }

    public Loan borrow(String memberId, String isbn) {
        Optional<Member> member = members.findById(memberId);
        Optional<Book> book = inventory.findBook(isbn);

        if (member.isEmpty() || book.isEmpty()) {
            throw new LoanRejectedException("Member or book not found.");
        }

        memberValidator.requireCanBorrow(member.get());
        inventory.requireAvailable(book.get());

        String memberType = resolveMemberType(member.get());
        int loanDays = loanRulesRegistry.rulesFor(memberType).loanPolicy().loanDays();
        LocalDate today = LocalDate.now(clock);
        Loan loan = new Loan(book.get(), member.get(), today, today.plusDays(loanDays));
        loans.saveCheckout(loan);
        loan.getBook().setAvailable(false);
        return loan;
    }

    public Loan returnBook(String memberId, String isbn) {
        Loan loan = findActiveLoan(memberId, isbn)
                .orElseThrow(() -> new LoanRejectedException("Active loan not found."));

        loan.setReturnDate(LocalDate.now(clock));
        loans.saveReturn(loan);
        loan.getBook().setAvailable(true);
        return loan;
    }

    public Optional<Loan> findActiveLoan(String memberId, String isbn) {
        return loans.findActive(memberId, isbn);
    }

    public List<Loan> listLoans() {
        return loans.findAll();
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
}
