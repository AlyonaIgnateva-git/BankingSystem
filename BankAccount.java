import java.util.concurrent.locks.ReentrantLock;

public class BankAccount {

    private final int accountId;
    private long balance;
    private final ReentrantLock lock = new ReentrantLock();

    public BankAccount(int accountId, long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException(
                    "Initial balance cannot be negative"
            );
        }

        this.accountId = accountId;
        this.balance = initialBalance;
    }

    public int getAccountId() {
        return accountId;
    }

    public long getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    // Блокировка счёта
    void lockAccount() {
        lock.lock();
    }

    void unlockAccount() {
        lock.unlock();
    }

    // Получение баланса без повторной блокировки
    long getBalanceUnsafe() {
        return balance;
    }

    // Изменение баланса без повторной блокировки
    void setBalanceUnsafe(long balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "Account #" + accountId +
                ", balance: " + getBalance() / 100.0;
    }
}
