package bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    public enum Type { DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT }

    private final Type type;
    private final BigDecimal amount;
    private final LocalDateTime timestamp;
    private final String note;

    public Transaction(Type type, BigDecimal amount, String note) {
        this.type = type;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
        this.note = note;
    }

    public Type getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getNote() { return note; }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s",
                timestamp,
                type,
                amount.setScale(2),
                (note == null || note.isBlank()) ? "-" : note);
    }
}
