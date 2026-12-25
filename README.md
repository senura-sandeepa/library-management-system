# Library Management System

Java 21 + JDBC + MySQL Library Management System refactored step-by-step across all five **SOLID** principles.

## Tech Stack
- **Language**: Java 21
- **Build & Test**: Maven, JUnit 5, Spotless (`spotless-maven-plugin`)
- **Database**: MySQL 8.0 (JDBC)

## Quick Start

1. **Create the MySQL database & tables**:
   - Run `src/main/resources/db/migration/V1__create_initial_tables.sql` in MySQL Workbench.
   - Optionally load sample records with `src/main/resources/db/seed/seed_sample_data.sql`.
2. **Configure credentials**:
   - Set `DB_USERNAME` and `DB_PASSWORD` (and `DB_URL` if not on `localhost:3306`), or create `src/main/resources/local.application.properties` (gitignored).
   - See [Team_Setup_and_Git_Guide.docx](Team_Setup_and_Git_Guide.docx) and [GIT_GUIDE.md](GIT_GUIDE.md) for full setup and Git workflow instructions.
3. **Run the application**:
   ```bash
   mvn compile exec:java "-Dexec.mainClass=com.librarymanagementsystem.Main"
   ```

## Checks & Tests

- **Formatting check (Spotless)**:
  ```bash
  mvn -B spotless:check
  ```
- **Unit & integration tests**:
  ```bash
  mvn -B test
  ```
  *(Note: `LibraryManagerTest` connects to the configured test database and clears rows before each test.)*

## SOLID Refactoring Documentation

All five SOLID refactoring stages are documented in [docs/README.md](docs/README.md):
- **3.1 SRP (`LMS-EP2-01`)**: [docs/srp/README.md](docs/srp/README.md)
- **3.2 OCP (`LMS-EP2-02`)**: [docs/ocp/README.md](docs/ocp/README.md)
- **3.3 LSP (`LMS-EP2-03`)**: [docs/lsp/Section_3.3_LSP.md](docs/lsp/Section_3.3_LSP.md)
- **3.4 ISP (`LMS-EP2-04`)**: [docs/isp/Section_3.4_ISP.md](docs/isp/Section_3.4_ISP.md)
- **3.5 DIP (`LMS-EP2-05`)**: [docs/dip/README.md](docs/dip/README.md)
