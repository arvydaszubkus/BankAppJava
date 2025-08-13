package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BankTest {

    private Bank bank;
    private Account alice;
    private Account bob;

    @BeforeEach
    void setup() {
        bank = new Bank();
        alice = bank.createAccount("Alice", BigDecimal.valueOf(500.00));
        bob = bank.createAccount("Bob", BigDecimal.valueOf(200.00));
    }

    @Test
    void testDepositIncreasesBalance() {
        bank.deposit(alice.getAccountNumber(), BigDecimal.valueOf(150.00));
        assertEquals(BigDecimal.valueOf(650.00).setScale(2), alice.getBalance());
    }

    @Test
    void testWithdrawDecreasesBalance() throws InsufficientFundsException {
        bank.withdraw(alice.getAccountNumber(), BigDecimal.valueOf(100.00));
        assertEquals(BigDecimal.valueOf(400.00).setScale(2), alice.getBalance());
    }

    @Test
    void testWithdrawInsufficientFundsThrows() {
        assertThrows(InsufficientFundsException.class, () ->
                bank.withdraw(bob.getAccountNumber(), BigDecimal.valueOf(500.00))
        );
    }

    @Test
    void testTransferMovesMoneyBetweenAccounts() throws InsufficientFundsException {
        bank.transfer(alice.getAccountNumber(), bob.getAccountNumber(), BigDecimal.valueOf(50.00));
        assertEquals(BigDecimal.valueOf(450.00).setScale(2), alice.getBalance());
        assertEquals(BigDecimal.valueOf(250.00).setScale(2), bob.getBalance());
    }

    @Test
    void testTransferInsufficientFundsThrows() {
        assertThrows(InsufficientFundsException.class, () ->
                bank.transfer(bob.getAccountNumber(), alice.getAccountNumber(), BigDecimal.valueOf(999.00))
        );
    }
}
