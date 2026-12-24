# OCP Verification Notes

Verified in the preparation environment:
- All production Java sources compile with `javac --release 21`.
- Strategy smoke checks pass for default rules, registration of a RESEARCHER rule,
  the 30-day loan policy, Rs. 600 late fine for 10 overdue days, and WeekendLoanPolicy.
- `LibraryManager.java` no longer contains the hardcoded `plusDays(14)` or
  `overdueDays * 50.0` calculations.
- An H2 in-memory test configuration and service-level injection test are included.

Not verified here:
- Maven lifecycle and JUnit execution, because Maven is not installed in the
  preparation environment. Run the commands below locally before pushing:
  1. `mvn -B spotless:check`
  2. `mvn -B test-compile`
  3. `mvn -B test`

This is Ticket 2 (OCP) only. Ticket 1 (SRP) is intentionally not integrated.
