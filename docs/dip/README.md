# Dependency Inversion Principle (DIP)

## Problem

The service layer previously named concrete JDBC repositories, the email sender,
and concrete report/output classes in its constructors. Each repository also
called the static database connection helper directly. This made the business
services depend on implementation details and made isolated substitution harder.

## Refactoring

- `BookStore`, `MemberStore`, and `LoanStore` describe the persistence operations
  needed by the services. The existing JDBC repositories implement these
  contracts, while services and unit tests can use other implementations.
- `ConnectionProvider` gives JDBC repositories an injectable connection source.
  `DatabaseConnection` is the production implementation. SQL statements and the
  loan transaction remain in the existing repository classes.
- `NotificationService` is the contract used by `LibraryManager`; the existing
  `EmailNotificationService` implements it.
- `ReportFormatter` and `ReceiptOutput` let the coordinator depend on the report
  and output operations it uses while preserving the existing separate
  formatting and printing responsibilities.
- `LoanRulesProvider` lets `LoanService` and `FineCalculator` read configured
  rules without depending on the concrete registry. `LoanRulesRegistry` still
  provides the existing defaults and registration behavior.
- `ApplicationContainer` is the composition root. It creates the JDBC
  repositories, services, notification, and presentation implementations.
  `Main` remains the entry point and asks the container for `LibraryOperations`.

The public library operations, business rules, SQL, schema, and transaction
handling are unchanged. Existing unit tests use repository and notification
contracts for test doubles. `BookRepositoryTest` verifies that the injected
connection provider is used.

## Diagrams

- [Before refactoring](dip-before.puml)
- [After refactoring](dip-after.puml)

## Verification

Run the complete suite with `mvn clean test`.
