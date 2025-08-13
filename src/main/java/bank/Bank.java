package bank;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class Bank {
    private final Map<String, Account> accounts = new HashMap<>();
    private final AtomicInteger nextAccount = new AtomicInteger(1000);

    public Account createAccount(String ownerName, BigDecimal initialDeposit) {
        String accNo = String.valueOf(nextAccount.getAndIncrement());
        Account a = new Account(accNo, ownerName, initialDeposit);
        accounts.put(accNo, a);
        return a;
    }

    public Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public Collection<Account> listAccounts() {
        return accounts.values();
    }

    public void deposit(String accountNumber, BigDecimal amount) {
        Account a = findAccount(accountNumber);
        if (a == null) throw new IllegalArgumentException("Account not found: " + accountNumber);
        a.deposit(amount);
    }

    public void withdraw(String accountNumber, BigDecimal amount) throws InsufficientFundsException {
        Account a = findAccount(accountNumber);
        if (a == null) throw new IllegalArgumentException("Account not found: " + accountNumber);
        a.withdraw(amount);
    }

    public void transfer(String fromAcc, String toAcc, BigDecimal amount) throws InsufficientFundsException {
        Account from = findAccount(fromAcc);
        Account to = findAccount(toAcc);
        if (from == null) throw new IllegalArgumentException("From account not found: " + fromAcc);
        if (to == null) throw new IllegalArgumentException("To account not found: " + toAcc);
        from.transferTo(to, amount);
    }
}

