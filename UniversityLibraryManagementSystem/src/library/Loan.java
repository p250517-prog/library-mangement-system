package library;

import java.io.Serializable;
import java.time.LocalDate;

public class Loan implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String loanId;
    private final String memberId;
    private final String barcode;
    private final LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int renewCount;

    public Loan(String loanId, String memberId, String barcode,
                LocalDate issueDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.barcode = barcode;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.renewCount = 0;
    }

    public String getLoanId() { return loanId; }
    public String getMemberId() { return memberId; }
    public String getBarcode() { return barcode; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public int getRenewCount() { return renewCount; }
    public boolean isActive() { return returnDate == null; }

    public void renew(LocalDate newDueDate) {
        dueDate = newDueDate;
        renewCount++;
    }

    public void markReturned(LocalDate date) {
        returnDate = date;
    }
}
