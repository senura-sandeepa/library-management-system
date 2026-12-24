## 3.3 Liskov Substitution Principle (LSP) - Member 3 (`LMS-EP2-03`)

**Principle.** Subtypes must be substitutable for their base types without altering the correctness of the program or throwing unexpected exceptions.

### Problem in the Baseline
`Member` declared `public abstract void borrowBook(Book book)`, forcing every subtype to implement borrowing behavior:
- `GuestMember.borrowBook(Book)` threw `UnsupportedOperationException("Guest members are not allowed to borrow books.")`, breaking substitutability whenever a caller held a `Member` reference.
- Callers across the system (`MemberValidator`, `ReportGenerator`, `FineCalculator`, `LoanService`, and `MemberRepository`) had to use `instanceof StudentMember` / `instanceof GuestMember` checks to work around the broken base contract.

### Refactoring
1. **Separated borrowing capability into `BorrowingMember`**:
   - `Member` now defines only universal member identity (`getMemberId()`, `getName()`, `getEmail()`), `abstract String getMemberType()`, and `boolean canBorrow()` (defaulting to `false`).
   - `BorrowingMember extends Member` overrides `canBorrow()` to `true` and provides `borrowBook(Book)`.
   - `StudentMember extends BorrowingMember` returns `"STUDENT"`.
   - `GuestMember extends Member` returns `"GUEST"` and inherits `canBorrow() == false` cleanly with no `UnsupportedOperationException`.
2. **Removed `instanceof` checks**:
   - `MemberValidator` delegates to `member.canBorrow()`.
   - `LoanService`, `FineCalculator`, `ReportGenerator`, and `MemberRepository.save` use `member.getMemberType()` polymorphically.

```mermaid
classDiagram
    class MEMBERS_TABLE {
        <<MySQL Table>>
        + varchar(20) member_id PK
        + varchar(100) name
        + varchar(150) email
        + enum member_type
    }

    class MemberRepository {
        + save(member) void
        + findById(memberId) Optional~Member~
        + findAll() List~Member~
    }

    class Member {
        <<abstract>>
        # memberId : String
        # name : String
        # email : String
        + getMemberId() String
        + getName() String
        + getEmail() String
        + getMemberType()* String
        + canBorrow() boolean
    }

    class BorrowingMember {
        <<abstract>>
        + canBorrow() boolean
        + borrowBook(book) boolean
    }

    class StudentMember {
        + getMemberType() String
    }

    class GuestMember {
        + getMemberType() String
    }

    class MemberValidator {
        + canBorrow(member) boolean
        + requireCanBorrow(member) void
    }

    class LoanService {
        + borrow(memberId, isbn) Loan
        + returnBook(memberId, isbn) Loan
        + findActiveLoan(memberId, isbn) Optional~Loan~
        + listLoans() List~Loan~
    }

    class FineCalculator {
        + calculate(loan, onDate) double
    }

    class ReportGenerator {
        + bookList(books) String
        + memberList(members) String
        + loanReport(loans) String
    }

    Member <|-- BorrowingMember
    Member <|-- GuestMember
    BorrowingMember <|-- StudentMember

    MemberRepository ..> MEMBERS_TABLE : reads & writes member_type
    MemberRepository ..> Member : maps via getMemberType()
    MemberValidator --> Member : calls canBorrow()
    LoanService --> MemberValidator
    LoanService --> Member : calls getMemberType()
    FineCalculator --> Member : calls getMemberType()
    ReportGenerator --> Member : calls getMemberType()
```

### Verification & Benefits
- Any `List<Member>` containing `StudentMember`, `GuestMember`, or custom subtypes can be iterated and checked via `canBorrow()` / `getMemberType()` without `instanceof` or `UnsupportedOperationException`.
- Any `List<BorrowingMember>` can call `borrowBook(Book)` safely.
- Verified by `MemberLspTest`, `MemberValidatorTest`, `LoanServiceTest`, and `PresentationTest`.
