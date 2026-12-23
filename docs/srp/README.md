# SRP refactoring (Member 1, LMS-EP2-01)

The SRP version is in `src/main/java/com/librarymanagementsystem/solid/srp`. The original `LibraryManager` is unchanged.

## Run the demo

1. Create the tables with `src/main/resources/db/migration/V1__create_initial_tables.sql`.
2. Load the sample data with `src/main/resources/db/seed/seed_sample_data.sql`.
3. Set `DB_USERNAME` and `DB_PASSWORD`, plus `DB_URL` if MySQL is not on `localhost:3306`.
4. Run:

```
mvn compile exec:java "-Dexec.mainClass=com.librarymanagementsystem.solid.srp.SrpMain"
```

## Run the SRP tests

These need no database:

```
mvn test "-Dtest=MemberValidatorTest,FineCalculatorTest,LoanServiceTest,PresentationTest"
```

`mvn test` on its own also runs `LibraryManagerTest`, which deletes all rows from the database it connects to. Point it at a test database.

## Diagrams

`srp-before.puml` and `srp-after.puml` are the PlantUML sources of the PNG files.
