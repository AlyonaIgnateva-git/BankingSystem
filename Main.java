import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

public class Main {

    public static void main(String[] args) {

        Bank bank = new Bank();

        // Создаём пять счетов с начальным балансом 1000 рублей
        for (int i = 1; i <= 5; i++) {
            bank.createAccount(i, 100000);
        }

        System.out.println("===== BANKING SYSTEM =====");

        System.out.println("Created accounts:");

        for (BankAccount account : bank.getAllAccounts()) {
            System.out.println(account);
        }

        long initialTotal = bank.getTotalBalance();

        System.out.println("\nInitial total balance: "
                + initialTotal / 100.0);

        // Создаём пул из 10 потоков
        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        // Выполняем 1000 случайных переводов
        for (int i = 0; i < 1000; i++) {

            executor.submit(() -> {

                ThreadLocalRandom random =
                        ThreadLocalRandom.current();

                int from = random.nextInt(1, 6);
                int to = random.nextInt(1, 6);

                // Счета отправителя и получателя должны отличаться
                while (to == from) {
                    to = random.nextInt(1, 6);
                }

                long amount = random.nextLong(1, 10001);

                bank.transfer(from, to, amount);
            });
        }

        executor.shutdown();

        try {
            if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                executor.shutdownNow();
                throw new RuntimeException(
                        "Transactions did not finish in time"
                );
            }

        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "Execution interrupted", e
            );
        }

        System.out.println("\n===== FINAL BALANCES =====");

        for (BankAccount account : bank.getAllAccounts()) {
            System.out.println(account);
        }

        long finalTotal = bank.getTotalBalance();

        System.out.println("\nInitial total: "
                + initialTotal / 100.0);

        System.out.println("Final total: "
                + finalTotal / 100.0);

        System.out.println("Total transactions: "
                + bank.getTransactions().size());

        // Проверяем сохранение общей суммы
        System.out.println("\nMoney conservation: "
                + (initialTotal == finalTotal));

        // Выводим последние 10 операций
        System.out.println("\n===== LAST 10 TRANSACTIONS =====");

        var log = bank.getTransactions();

        int start = Math.max(0, log.size() - 10);

        for (int i = start; i < log.size(); i++) {
            System.out.println(log.get(i));
        }

        System.out.println("\n===== BANKING SYSTEM FINISHED =====");
    }
}
