package bank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class BankApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("Welcome to the Bank Simulation!");

        while (running) {
            printMenu();
            String choice = readLine("Choose option:");
            switch (choice) {
                case "1": createAccount(); break;
                case "2": deposit(); break;
                case "3": withdraw(); break;
                case "4": transfer(); break;
                case "5": showAccount(); break;
                case "6": listAccounts(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option. Try again.");
            }
            System.out.println();
        }

        System.out.println("Goodbye!");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("=== Menu ===");
        System.out.println("1) Create account");
        System.out.println("2) Deposit");
        System.out.println("3) Withdraw");
        System.out.println("4) Transfer");
        System.out.println("5) Show account details");
        System.out.println("6) List all accounts");
        System.out.println("0) Exit");
    }

    private static void createAccount() {
        String owner = readLine("Owner name:");
        BigDecimal initial = readBigDecimal("Initial deposit (or blank for 0):", true);
        Account a = bank.createAccount(owner, initial);
        System.out.println("Created: " + a);
    }

    private static void deposit() {
        String acc = readLine("Account number:");
        BigDecimal amount = readBigDecimal("Amount to deposit:", false);
        try {
            bank.deposit(acc, amount);
            System.out.println("Deposit successful. New balance: " + bank.findAccount(acc).getBalance());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void withdraw() {
        String acc = readLine("Account number:");
        BigDecimal amount = readBigDecimal("Amount to withdraw:", false);
        try {
            bank.withdraw(acc, amount);
            System.out.println("Withdrawal successful. New balance: " + bank.findAccount(acc).getBalance());
        } catch (InsufficientFundsException e) {
            System.out.println("Insufficient funds: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void transfer() {
        String from = readLine("From account number:");
        String to = readLine("To account number:");
        BigDecimal amount = readBigDecimal("Amount to transfer:", false);
        try {
            bank.transfer(from, to, amount);
            System.out.println("Transfer successful.");
            System.out.println("From balance: " + bank.findAccount(from).getBalance());
            System.out.println("To balance:   " + bank.findAccount(to).getBalance());
        } catch (InsufficientFundsException e) {
            System.out.println("Insufficient funds: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showAccount() {
        String acc = readLine("Account number:");
        Account a = bank.findAccount(acc);
        if (a == null) {
            System.out.println("Account not found.");
            return;
        }
        System.out.println(a);
        System.out.println("Transactions:");
        a.getHistory().forEach(t -> System.out.println(" " + t));
    }

    private static void listAccounts() {
        System.out.println("Accounts:");
        bank.listAccounts().forEach(a -> System.out.println(" " + a));
    }

    private static String readLine(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    // allowBlank -> returns ZERO for blank input (used for optional initial deposit)
    private static BigDecimal readBigDecimal(String prompt, boolean allowBlank) {
        while (true) {
            String s = readLine(prompt);
            if (s.isBlank() && allowBlank) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);
            try {
                return new BigDecimal(s).setScale(2, RoundingMode.HALF_EVEN);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric amount (e.g. 100.00).");
            }
        }
    }
}

