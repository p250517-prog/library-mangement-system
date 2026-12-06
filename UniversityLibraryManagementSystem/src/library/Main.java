package library;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String LIBRARIAN_USERNAME = "admin";
    private static final String LIBRARIAN_PASSWORD = "admin123";

    private static LibraryData data;
    private static LibraryService library;

    public static void main(String[] args) {
        DataStore store = new DataStore();
        data = store.load();
        library = new LibraryService(data);

        System.out.println("==========================================");
        System.out.println("     UNIVERSITY LIBRARY MANAGEMENT");
        System.out.println("==========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Member registration");
            System.out.println("2. Member login");
            System.out.println("3. Librarian login");
            System.out.println("0. Exit");
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1: registerMember(); break;
                case 2: memberLogin(); break;
                case 3: librarianLogin(); break;
                case 0:
                    store.save(data);
                    running = false;
                    System.out.println("Data saved. Goodbye.");
                    break;
                default: System.out.println("Invalid option.");
            }
            store.save(data);
        }
        scanner.close();
    }

    private static void registerMember() {
        System.out.println("\n--- Member Registration ---");
        String name = readText("Full name: ");
        String email = readText("Email: ");
        String password = readText("Create password: ");
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            System.out.println("All fields are required.");
            return;
        }
        Member member = library.registerMember(name, email, password);
        System.out.println("Registration successful.");
        System.out.println("Your Member ID is: " + member.getMemberId());
        System.out.println("Keep this ID. You will need it to log in.");
    }

    private static void memberLogin() {
        System.out.println("\n--- Member Login ---");
        String id = readText("Member ID: ");
        String password = readText("Password: ");
        if (!library.authenticateMember(id, password)) {
            System.out.println("Invalid member ID or password.");
            return;
        }
        Member member = library.findMember(id);
        System.out.println("Welcome, " + member.getName() + "!");
        memberMenu(member);
    }

    private static void librarianLogin() {
        System.out.println("\n--- Librarian Login ---");
        String username = readText("Username: ");
        String password = readText("Password: ");
        if (!LIBRARIAN_USERNAME.equals(username) || !LIBRARIAN_PASSWORD.equals(password)) {
            System.out.println("Invalid librarian credentials.");
            return;
        }
        librarianMenu();
    }

    private static void memberMenu(Member member) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Member Menu (" + member.getMemberId() + ") ---");
            System.out.println("1. Search catalogue");
            System.out.println("2. View all books");
            System.out.println("3. Reserve a borrowed book");
            System.out.println("4. Renew a loan");
            System.out.println("5. Return a book");
            System.out.println("6. View borrowing history");
            System.out.println("7. View due-date reminders");
            System.out.println("8. Check current fine for a book");
            System.out.println("0. Logout");
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1: searchBooks(); break;
                case 2: showBooks(library.getBooks()); break;
                case 3:
                    System.out.println(library.reserveBook(member.getMemberId(),
                            readText("Book barcode: ")));
                    break;
                case 4:
                    System.out.println(library.renewLoan(member.getMemberId(),
                            readText("Book barcode: ")));
                    break;
                case 5:
                    System.out.println(library.returnBook(member.getMemberId(),
                            readText("Book barcode: ")));
                    break;
                case 6: showMemberHistory(member); break;
                case 7: showReminders(member); break;
                case 8:
                    String barcode = readText("Book barcode: ");
                    System.out.printf("Current fine: Rs. %.2f%n",
                            library.getCurrentFine(member.getMemberId(), barcode));
                    break;
                case 0: loggedIn = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void librarianMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Librarian Menu ---");
            System.out.println("1. Add book");
            System.out.println("2. Remove book");
            System.out.println("3. View all books");
            System.out.println("4. Search catalogue");
            System.out.println("5. Issue book to member");
            System.out.println("6. Register a member");
            System.out.println("7. View all members");
            System.out.println("8. Return a book for a member");
            System.out.println("9. Management reports");
            System.out.println("0. Logout");
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1: addBook(); break;
                case 2:
                    System.out.println(library.removeBook(readText("Book barcode: "))
                            ? "Book removed." : "Book not found, borrowed, or reserved.");
                    break;
                case 3: showBooks(library.getBooks()); break;
                case 4: searchBooks(); break;
                case 5:
                    String memberId = readText("Member ID: ");
                    String barcode = readText("Book barcode: ");
                    System.out.println(library.issueBook(memberId, barcode));
                    break;
                case 6: registerMember(); break;
                case 7:
                    if (library.getMembers().isEmpty()) System.out.println("No members registered.");
                    for (Member member : library.getMembers()) System.out.println(member);
                    break;
                case 8:
                    System.out.println(library.returnBook(readText("Member ID: "),
                            readText("Book barcode: ")));
                    break;
                case 9: showReports(); break;
                case 0: loggedIn = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void addBook() {
        System.out.println("\n--- Add Book ---");
        String barcode = readText("Barcode (unique): ");
        String title = readText("Title: ");
        String author = readText("Author: ");
        String subject = readText("Subject: ");
        String isbn = readText("ISBN (unique): ");

        if (barcode.isBlank() || title.isBlank() || author.isBlank()
                || subject.isBlank() || isbn.isBlank()) {
            System.out.println("All fields are required.");
            return;
        }
        boolean added = library.addBook(new Book(barcode, title, author, subject, isbn));
        System.out.println(added ? "Book added successfully." : "Barcode or ISBN already exists.");
    }

    private static void searchBooks() {
        String query = readText("Enter title, author, subject, ISBN, or barcode: ");
        showBooks(library.searchBooks(query));
    }

    private static void showBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        for (Book book : books) System.out.println(book);
    }

    private static void showMemberHistory(Member member) {
        List<Loan> loans = library.getMemberLoans(member.getMemberId());
        if (loans.isEmpty()) {
            System.out.println("No borrowing history found.");
            return;
        }
        for (Loan loan : loans) {
            Book book = library.findBook(loan.getBarcode());
            String title = book == null ? loan.getBarcode() : book.getTitle();
            System.out.println("Book: " + title + " | Issued: " + loan.getIssueDate()
                    + " | Due: " + loan.getDueDate()
                    + " | Returned: " + (loan.getReturnDate() == null ? "Not returned" : loan.getReturnDate()));
        }
    }

    private static void showReminders(Member member) {
        List<String> reminders = library.getDueReminders(member.getMemberId());
        if (reminders.isEmpty()) {
            System.out.println("No books are due within the next 3 days, and no overdue books were found.");
            return;
        }
        for (String reminder : reminders) System.out.println("- " + reminder);
    }

    private static void showReports() {
        System.out.println("\n--- Popular Titles ---");
        Map<String, Integer> popular = library.popularTitles();
        if (popular.isEmpty()) {
            System.out.println("No borrowing records yet.");
        } else {
            popular.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .forEach(entry -> System.out.println(entry.getKey()
                            + " | Borrowed " + entry.getValue() + " time(s)"));
        }

        System.out.println("\n--- Overdue Items ---");
        List<Loan> overdue = library.getOverdueLoans();
        if (overdue.isEmpty()) {
            System.out.println("No overdue books.");
        } else {
            for (Loan loan : overdue) {
                Book book = library.findBook(loan.getBarcode());
                String title = book == null ? loan.getBarcode() : book.getTitle();
                System.out.println("Member: " + loan.getMemberId() + " | Book: " + title
                        + " | Due date: " + loan.getDueDate()
                        + " | Current fine: Rs. "
                        + String.format(java.util.Locale.ROOT, "%.2f",
                        library.getCurrentFine(loan.getMemberId(), loan.getBarcode())));
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
