package library;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String memberId;
    private final String barcode;
    private final LocalDateTime reservationDate;

    public Reservation(String memberId, String barcode) {
        this.memberId = memberId;
        this.barcode = barcode;
        this.reservationDate = LocalDateTime.now();
    }

    public String getMemberId() { return memberId; }
    public String getBarcode() { return barcode; }
    public LocalDateTime getReservationDate() { return reservationDate; }
}
