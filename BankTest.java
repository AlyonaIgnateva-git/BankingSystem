import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class BankTest {

    public static void main(String[] args) {

        testAccountCreation();
        testDeposit();
        testWithdraw();
        testTransfer();
        testNegativeBalance();
        testConcurrentTransfers();

        System.out.println("\nAll tests passed!");
    }

    // Проверка создания счёта
    private static void testAccountCreation() {

        Bank bank = new Bank();

        BankAccount account = bank.createAccount(1, 10000);

        check(account.getBalance() == 10000,
                "Account creation test failed");

        System.out.println("Account creation: PASSED");
    }

    // Проверка пополнения
    private static void testDeposit() {

        Bank bank = new Bank();

        bank.createAccount(1, 10000);

        check(bank.deposit(1, 5000),
                "Deposit operation failed");

        check(bank.getAccount(1).getBalance() == 15000,
                "Incorrect balance after deposit");

        System.out.println("Deposit: PASSED");
    }

    // Проверка снятия денег
    private static void testWithdraw() {

        Bank bank = new Bank();

        bank.createAccount(1, 10000);

        check(bank.withdraw(1, 3000),
                "Withdraw operation failed");

        check(bank.getAccount(1).getBalance() == 7000,
                "Incorrect balance after withdrawal");

        System.out.println("Withdraw: PASSED");
    }

    // Проверка перевода
    private static void testTransfer() {

        Bank bank = new Bank();

        bank.createAccount(1, 10000);
        bank.createAccount(2, 5000);

        check(bank.transfer(1, 2, 3000),
                "Transfer operation failed");

        check(bank.getAccount(1).getBalance() == 7000,
                "Incorrect sender balance");

        check(bank.getAccount(2).getBalance() == 8000,
                "Incorrect receiver balance");

        check(bank.getTotalBalance() == 15000,
                "Total balance was changed");

        System.out.println("Transfer: PASSED");
    }

    // Проверка запрета отрицательного баланса
    private static void testNegativeBalance() {

        Bank bank = new Bank();

        bank.createAccount(1, 1000);

        check(!bank.withdraw(1, 2000),
                "Withdrawal should have failed");

        check(bank.getAccount(1).getBalance() == 1000,
                "Negative balance protection failed");

        check(!bank.deposit(1, -500),
                "Negative deposit should have failed");

        System.out.println("Negative balance protection: PASSED");
    }

    // Проверка одновременных переводов
    private static void testConcurrentTransfers() {

        Bank bank = new Bank();

        bank.createAccount(1, 100000);
        bank.createAccount(2, 100000);

        long initialTotal = bank.getTotalBalance();

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        // Выполняем 1000 переводов по 100 копеек
        for (int i = 0; i < 1000; i++) {

            final int transactionNumber = i;

            executor.submit(() -> {

                if (transactionNumber % 2 == 0) {
                    bank.transfer(1, 2, 100);
                } else {
                    bank.transfer(2, 1, 100);
                }
            });
        }

        executor.shutdown();

        try {
            check(executor.awaitTermination(
                    1, TimeUnit.MINUTES
            ), "Concurrent transactions timeout");

        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Test interrupted", e
            );
        }

        long finalTotal = bank.getTotalBalance();

        check(initialTotal == finalTotal,
                "Money conservation test failed");

        check(bank.getAccount(1).getBalance() >= 0,
                "Account 1 has negative balance");

        check(bank.getAccount(2).getBalance() >= 0,
                "Account 2 has negative balance");

        check(bank.getTransactions().size() == 1000,
                "Transaction log is incorrect");

        System.out.println("Concurrent transfers: PASSED");
        System.out.println("1000 transactions completed.");
        System.out.println("Total balance preserved: PASSED");
    }

    // Общий метод проверки
    private static void check(
            boolean condition,
            String errorMessage
    ) {
        if (!condition) {
            throw new AssertionError(errorMessage);
        }
    }
}
