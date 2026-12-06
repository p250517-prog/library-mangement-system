# University Library Management System (Java)

A beginner-friendly, console-based Java project using OOP, SRP, OCP, `ArrayList`,
and local file persistence. It uses only the Java standard library.

## Requirements
- JDK 17 or newer (JDK 11 should also work)
- VS Code with the "Extension Pack for Java", or a terminal

## Run from a terminal

1. Extract this ZIP file.
2. Open the `UniversityLibraryManagementSystem` folder in VS Code.
3. Open the terminal in that folder.
4. Compile:

   **Windows**
   ```powershell
   javac -d out src\library\*.java
   ```

   **macOS / Linux**
   ```bash
   javac -d out src/library/*.java
   ```

5. Run:

   ```bash
   java -cp out library.Main
   ```

The program creates `library-data.dat` in the folder from which you run it.
That file stores books, members, loans, and reservations between runs.
Do not delete it if you want to keep your saved records.

## Default librarian login
- Username: `admin`
- Password: `admin123`

Change these credentials in `src/library/Main.java` if you want different demo credentials.

## Suggested first test

1. Start the program.
2. Choose `3` and log in as the librarian (`admin` / `admin123`).
3. Choose `1` to add a book. Example:
   - Barcode: `B001`
   - Title: `Clean Code`
   - Author: `Robert Martin`
   - Subject: `Software Engineering`
   - ISBN: `9780132350884`
4. Log out.
5. Choose `1` on the main menu to register a member. Remember the generated Member ID and password.
6. Log in as that member and view/search the catalogue.
7. Log out, log in as librarian, and issue the book to the member using the member ID and barcode.
8. Log back in as the member to view borrowing history, renew, or return the book.

## Design notes

- **SRP:** `Book`, `Member`, `Loan`, `Reservation`, `DataStore`, `FineCalculator`,
  and `LibraryService` have separate responsibilities.
- **OCP:** `FineCalculator` uses the `FinePolicy` interface. A new fine policy can
  be added by implementing `FinePolicy`, without changing `FineCalculator`.
- **Development approach:** The application can be built and tested in iterations:
  catalogue/members, loans/returns, reservations/fines, then reports.
- **Architecture:** `Main` is the console presentation layer, `LibraryService` and
  `FineCalculator` are the business logic, and `DataStore` handles persistence.

## Current rules in this student project
- Standard fine: Rs. 10 per overdue day.
- Loan period: 14 days.
- Maximum active loans per member: 5.
- A loan can be renewed once, for another 14 days.
- Due-date reminders appear when a book is due within 3 days or is overdue.

## Important limitations

This is a classroom/demo application, not a production library system.
It uses local Java object serialization, a console interface, and demo librarian
credentials. SHA-256 is used to avoid storing member passwords as plain text, but
production authentication should use a dedicated password-hashing method such as
Argon2, bcrypt, or PBKDF2, plus proper access controls. The two-second search
target and off-campus access require deployment and performance testing; they are
not guaranteed by this local console version. Automatic email/SMS reminders are
not configured; reminders are displayed inside the member account.
