package library;

import java.time.LocalDate;
import java.util.*;

public class LibraryService {
    private static final int LOAN_DAYS = 14;
    private static final int MAX_ACTIVE_LOANS = 5;
    private static final int MAX_RENEWALS = 1;

    private final LibraryData data;
    private final FineCalculator fineCalculator;

    public LibraryService(LibraryData data) {
        this.data = data;
        this.fineCalculator = new FineCalculator(new StandardFinePolicy());
    }

    public List<Book> getBooks() { return data.getBooks(); }
    public List<Member> getMembers() { return data.getMembers(); }
    public List<Loan> getLoans() { return data.getLoans(); }
    public List<Reservation> getReservations() { return data.getReservations(); }

    public Book findBook(String barcode) {
        for (Book book : data.getBooks()) {
            if (book.getBarcode().equalsIgnoreCase(barcode)) return book;
        }
        return null;
    }

    public Member findMember(String memberId) {
        for (Member member : data.getMembers()) {
            if (member.getMemberId().equalsIgnoreCase(memberId)) return member;
        }
        return null;
    }

    public Member registerMember(String name, String email, String password) {
        String memberId = "M" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        Member member = new Member(memberId, name, email, PasswordUtil.hash(password));
        data.getMembers().add(member);
        return member;
    }

    public boolean authenticateMember(String memberId, String password) {
        Member member = findMember(memberId);
        return member != null && member.getPasswordHash().equals(PasswordUtil.hash(password));
    }

    public boolean addBook(Book book) {
        if (findBook(book.getBarcode()) != null) return false;
        for (Book existing : data.getBooks()) {
            if (existing.getIsbn().equalsIgnoreCase(book.getIsbn())) return false;
        }
        data.getBooks().add(book);
        return true;
    }

    public boolean removeBook(String barcode) {
        Book book = findBook(barcode);
        if (book == null || !book.isAvailable()) return false;
        for (Reservation reservation : data.getReservations()) {
            if (reservation.getBarcode().equalsIgnoreCase(barcode)) return false;
        }
        return data.getBooks().remove(book);
    }

    public List<Book> searchBooks(String query) {
        String q = query.toLowerCase(Locale.ROOT);
        List<Book> results = new ArrayList<>();
        for (Book book : data.getBooks()) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(q)
                    || book.getSubject().toLowerCase(Locale.ROOT).contains(q)
                    || book.getIsbn().toLowerCase(Locale.ROOT).contains(q)
                    || book.getBarcode().toLowerCase(Locale.ROOT).contains(q)) {
                results.add(book);
            }
        }
        return results;
    }

    public String issueBook(String memberId, String barcode) {
        Member member = findMember(memberId);
        Book book = findBook(barcode);
        if (member == null) return "Member not found.";
        if (book == null) return "Book not found.";
        if (!book.isAvailable()) return "Book is currently borrowed.";

        Reservation firstReservation = firstReservationFor(barcode);
        if (firstReservation != null && !firstReservation.getMemberId().equalsIgnoreCase(memberId)) {
            return "This book is reserved by another member.";
        }

        int activeLoans = 0;
        for (Loan loan : data.getLoans()) {
            if (loan.isActive() && loan.getMemberId().equalsIgnoreCase(memberId)) activeLoans++;
        }
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            return "A member can have a maximum of " + MAX_ACTIVE_LOANS + " active loans.";
        }

        LocalDate today = LocalDate.now();
        data.getLoans().add(new Loan(UUID.randomUUID().toString(), memberId,
                barcode, today, today.plusDays(LOAN_DAYS)));
        book.setAvailable(false);
        if (firstReservation != null) data.getReservations().remove(firstReservation);
        return "Book issued successfully. Due date: " + today.plusDays(LOAN_DAYS);
    }

    public String returnBook(String memberId, String barcode) {
        Book book = findBook(barcode);
        if (book == null) return "Book not found.";

        Loan activeLoan = findActiveLoan(memberId, barcode);
        if (activeLoan == null) return "No active loan found for this member and book.";

        LocalDate today = LocalDate.now();
        double fine = fineCalculator.calculate(activeLoan.getDueDate(), today);
        activeLoan.markReturned(today);
        book.setAvailable(true);

        if (fine > 0) return String.format(Locale.ROOT,
                "Book returned. Overdue fine: Rs. %.2f", fine);
        return "Book returned successfully. No fine is due.";
    }

    public String renewLoan(String memberId, String barcode) {
        Loan loan = findActiveLoan(memberId, barcode);
        if (loan == null) return "No active loan found.";
        if (loan.getRenewCount() >= MAX_RENEWALS) return "This loan has already been renewed.";
        if (LocalDate.now().isAfter(loan.getDueDate())) return "Overdue loans cannot be renewed.";
        if (firstReservationFor(barcode) != null) return "This book has a pending reservation.";

        loan.renew(loan.getDueDate().plusDays(LOAN_DAYS));
        return "Loan renewed. New due date: " + loan.getDueDate();
    }

    public String reserveBook(String memberId, String barcode) {
        Book book = findBook(barcode);
        if (findMember(memberId) == null) return "Member not found.";
        if (book == null) return "Book not found.";
        if (book.isAvailable()) return "This book is available. You can borrow it instead.";
        for (Reservation reservation : data.getReservations()) {
            if (reservation.getBarcode().equalsIgnoreCase(barcode)
                    && reservation.getMemberId().equalsIgnoreCase(memberId)) {
                return "You have already reserved this book.";
            }
        }
        data.getReservations().add(new Reservation(memberId, barcode));
        return "Reservation placed successfully.";
    }

    public List<Loan> getMemberLoans(String memberId) {
        List<Loan> results = new ArrayList<>();
        for (Loan loan : data.getLoans()) {
            if (loan.getMemberId().equalsIgnoreCase(memberId)) results.add(loan);
        }
        return results;
    }

    public List<String> getDueReminders(String memberId) {
        List<String> reminders = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Loan loan : data.getLoans()) {
            if (loan.isActive() && loan.getMemberId().equalsIgnoreCase(memberId)) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(today, loan.getDueDate());
                Book book = findBook(loan.getBarcode());
                String title = book == null ? loan.getBarcode() : book.getTitle();
                if (days < 0) {
                    reminders.add(title + " is overdue by " + (-days) + " day(s).");
                } else if (days <= 3) {
                    reminders.add(title + " is due in " + days + " day(s), on " + loan.getDueDate() + ".");
                }
            }
        }
        return reminders;
    }

    public double getCurrentFine(String memberId, String barcode) {
        Loan loan = findActiveLoan(memberId, barcode);
        if (loan == null) return 0;
        return fineCalculator.calculate(loan.getDueDate(), LocalDate.now());
    }

    public Map<String, Integer> popularTitles() {
        Map<String, Integer> counts = new HashMap<>();
        for (Loan loan : data.getLoans()) {
            Book book = findBook(loan.getBarcode());
            if (book != null) counts.put(book.getTitle(), counts.getOrDefault(book.getTitle(), 0) + 1);
        }
        return counts;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> results = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Loan loan : data.getLoans()) {
            if (loan.isActive() && loan.getDueDate().isBefore(today)) results.add(loan);
        }
        return results;
    }

    private Loan findActiveLoan(String memberId, String barcode) {
        for (Loan loan : data.getLoans()) {
            if (loan.isActive()
                    && loan.getMemberId().equalsIgnoreCase(memberId)
                    && loan.getBarcode().equalsIgnoreCase(barcode)) return loan;
        }
        return null;
    }

    private Reservation firstReservationFor(String barcode) {
        Reservation first = null;
        for (Reservation reservation : data.getReservations()) {
            if (reservation.getBarcode().equalsIgnoreCase(barcode)
                    && (first == null || reservation.getReservationDate().isBefore(first.getReservationDate()))) {
                first = reservation;
            }
        }
        return first;
    }
}
