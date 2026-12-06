package library;

import java.io.Serializable;

public class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String barcode;
    private final String title;
    private final String author;
    private final String subject;
    private final String isbn;
    private boolean available;

    public Book(String barcode, String title, String author, String subject, String isbn) {
        this.barcode = barcode;
        this.title = title;
        this.author = author;
        this.subject = subject;
        this.isbn = isbn;
        this.available = true;
    }

    public String getBarcode() { return barcode; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getSubject() { return subject; }
    public String getIsbn() { return isbn; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return "Barcode: " + barcode + " | Title: " + title + " | Author: " + author
                + " | Subject: " + subject + " | ISBN: " + isbn
                + " | Status: " + (available ? "Available" : "Borrowed");
    }
}
