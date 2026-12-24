# LSP refactoring (Member 3, LMS-EP2-03)

Refactored the `Member` class hierarchy in `com.librarymanagementsystem.model` so every subtype honors its base contract without throwing `UnsupportedOperationException` or requiring `instanceof` checks.

## What changed

- **`Member`**: Removed `abstract void borrowBook(Book)` and added `abstract String getMemberType()` and `boolean canBorrow()` (default `false`).
- **`BorrowingMember`**: New abstract subtype of `Member` for members permitted to borrow (`canBorrow() == true`, `borrowBook(Book)`).
- **`StudentMember`**: Extends `BorrowingMember` and returns `"STUDENT"`.
- **`GuestMember`**: Extends `Member` directly and inherits `canBorrow() == false`, eliminating `UnsupportedOperationException`.
- **Removed `instanceof` checks**: `MemberValidator`, `FineCalculator`, `LoanService`, `ReportGenerator`, and `MemberRepository.save` now use `member.canBorrow()` and `member.getMemberType()` polymorphically.

## Run the LSP tests

```bash
mvn test "-Dtest=MemberLspTest,MemberValidatorTest,LoanServiceTest,PresentationTest"
```
