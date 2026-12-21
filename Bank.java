import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Bank {

    private final Map<Integer, BankAccount> accounts =
            new ConcurrentHashMap<>();

    private final List<Transaction> transactions =
            new CopyOnWriteArrayList<>();

    public BankAccount createAccount(int accountId, long initialBalance) {

        BankAccount account = new BankAccount(accountId, initialBalance);

        if (accounts.putIfAbsent(accountId, account) != null) {
            throw new IllegalArgumentException(
                    "Account already exists: " + accountId
            );
        }

        return account;
    }

    public BankAccount getAccount(int accountId) {
        BankAccount account = accounts.get(accountId);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account not found: " + accountId
            );
        }

        return account;
    }

    // Пополнение счёта
    public boolean deposit(int accountId, long amount) {

        if (amount <= 0) {
            return false;
        }

        BankAccount account = getAccount(accountId);
        boolean success = false;

        account.lockAccount();

        try {
            long newBalance = Math.addExact(
                    account.getBalanceUnsafe(), amount
            );

            account.setBalanceUnsafe(newBalance);
            success = true;

        } catch (ArithmeticException e) {
            success = false;

        } finally {
            account.unlockAccount();
        }

        transactions.add(new Transaction(
                "DEPOSIT", 0, accountId, amount, success
        ));

        return success;
    }

    public boolean withdraw(int accountId, long amount) {

        if (amount <= 0) {
            return false;
        }

        BankAccount account = getAccount(accountId);
        boolean success = false;

        account.lockAccount();

        try {
            long currentBalance = account.getBalanceUnsafe();

            if (currentBalance >= amount) {
                account.setBalanceUnsafe(currentBalance - amount);
                success = true;
            }

        } finally {
            account.unlockAccount();
        }

        transactions.add(new Transaction(
                "WITHDRAW", accountId, 0, amount, success
        ));

        return success;
    }

    public boolean transfer(
            int fromAccountId,
            int toAccountId,
            long amount
    ) {

        if (amount <= 0) {
            return false;
        }

        BankAccount from = getAccount(fromAccountId);
        BankAccount to = getAccount(toAccountId);

        if (from == to) {
            transactions.add(new Transaction(
                    "TRANSFER",
                    fromAccountId,
                    toAccountId,
                    amount,
                    true
            ));
            return true;
        }

        // Блокируем счета в одинаковом порядке, чтобы избежать Deadlock
        BankAccount first = fromAccountId < toAccountId ? from : to;
        BankAccount second = fromAccountId < toAccountId ? to : from;

        boolean success = false;

        first.lockAccount();
        second.lockAccount();

        try {
            long fromBalance = from.getBalanceUnsafe();
            long toBalance = to.getBalanceUnsafe();

            if (fromBalance >= amount) {

                long newToBalance = Math.addExact(toBalance, amount);

                from.setBalanceUnsafe(fromBalance - amount);
                to.setBalanceUnsafe(newToBalance);

                success = true;
            }

        } catch (ArithmeticException e) {
            success = false;

        } finally {
            second.unlockAccount();
            first.unlockAccount();
        }

        transactions.add(new Transaction(
                "TRANSFER",
                fromAccountId,
                toAccountId,
                amount,
                success
        ));

        return success;
    }

    public long getTotalBalance() {

        long total = 0;

        for (BankAccount account : accounts.values()) {
            account.lockAccount();

            try {
                total = Math.addExact(
                        total,
                        account.getBalanceUnsafe()
                );
            } finally {
                account.unlockAccount();
            }
        }

        return total;
    }

    public Collection<BankAccount> getAllAccounts() {
        return Collections.unmodifiableCollection(
                new ArrayList<>(accounts.values())
        );
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(
                new ArrayList<>(transactions)
        );
    }

    public void printTransactionLog() {

        System.out.println("\n===== TRANSACTION LOG =====");

        for (Transaction transaction : transactions) {
            System.out.println(transaction);
        }

        System.out.println("===========================\n");
    }
}
