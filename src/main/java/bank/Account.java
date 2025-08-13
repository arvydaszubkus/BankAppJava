package bank;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String accountNumber;
    private final String ownerName;
    private BigDecimal balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, String ownerName, BigDecimal initialDeposit) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new IllegalArgumentException("Owner name is required.");
        }
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = (initialDeposit == null ? BigDecimal.ZERO : scale(initialDeposit));
        if (this.balance.compareTo(BigDecimal.ZERO) > 0) {
            history.add(new Transaction(Transaction.Type.DEPOSIT, this.balance, "Initial deposit"));
        }
    }

    private static BigDecimal scale(BigDecimal x) {
        return x.setScale(2, RoundingMode.HALF_EVEN);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }

    public synchronized BigDecimal getBalance() {
        return scale(balance);
    }

    public synchronized void deposit(BigDecimal amount) {
        validatePositive(amount, "Deposit amount must be positive.");
        amount = scale(amount);
        balance = balance.add(amount);
        history.add(new Transaction(Transaction.Type.DEPOSIT, amount, null));
    }

    public synchronized void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validatePositive(amount, "Withdrawal amount must be positive.");
        amount = scale(amount);
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Balance: " + getBalance());
        }
        balance = balance.subtract(amount);
        history.add(new Transaction(Transaction.Type.WITHDRAWAL, amount, null));
    }

    /**
     * Transfer without double-logging: directly adjusts balances and records TRANSFER_* once.
     */
    public synchronized void transferTo(Account target, BigDecimal amount) throws InsufficientFundsException {
        if (target == null) throw new IllegalArgumentException("Target account is null.");
        if (this == target) throw new IllegalArgumentException("Cannot transfer to the same account.");
        validatePositive(amount, "Transfer amount must be positive.");
        amount = scale(amount);

        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Balance: " + getBalance());
        }

        // Adjust balances
        this.balance = this.balance.subtract(amount);
        synchronized (target) {
            target.balance = target.balance.add(amount);
            // Record transactions (once each)
            this.history.add(new Transaction(Transaction.Type.TRANSFER_OUT, amount, "To: " + target.getAccountNumber()));
            target.history.add(new Transaction(Transaction.Type.TRANSFER_IN, amount, "From: " + this.getAccountNumber()));
        }
    }

    public synchronized List<Transaction> getHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    private static void validatePositive(BigDecimal amount, String msg) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(msg);
        }
    }

    @Override
    public String toString() {
        return String.format("Account[%s] Owner: %s Balance: %s", accountNumber, ownerName, getBalance());
    }
}

