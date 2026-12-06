package library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FineCalculator {
    private final FinePolicy finePolicy;

    public FineCalculator(FinePolicy finePolicy) {
        this.finePolicy = finePolicy;
    }

    public double calculate(LocalDate dueDate, LocalDate returnOrToday) {
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnOrToday);
        return finePolicy.calculateFine(overdueDays);
    }
}
