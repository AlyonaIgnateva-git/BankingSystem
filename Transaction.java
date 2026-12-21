import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private final String type;
    private final int fromAccount;
    private final int toAccount;
    private final long amount;
    private final boolean successful;
    private final LocalDateTime timestamp;

    public Transaction(
            String type,
            int fromAccount,
            int toAccount,
            long amount,
            boolean successful
    ) {
        this.type = type;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.successful = successful;
        this.timestamp = LocalDateTime.now();
    }

    public String getType() {
        return type;
    }

    public int getFromAccount() {
        return fromAccount;
    }

    public int getToAccount() {
        return toAccount;
    }

    public long getAmount() {
        return amount;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        return "[" + timestamp.format(formatter) + "] " +
                type +
                " | From: " + fromAccount +
                " | To: " + toAccount +
                " | Amount: " + String.format("%.2f", amount / 100.0) +
                " | Status: " + (successful ? "SUCCESS" : "FAILED");
    }
}
