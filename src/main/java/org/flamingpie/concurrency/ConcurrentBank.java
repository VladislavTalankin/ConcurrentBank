package org.flamingpie.concurrency;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConcurrentBank {

    private final List<BankAccount> accounts = new CopyOnWriteArrayList<>();

    public BankAccount createAccount(double balance) {
        return createAccount(BigDecimal.valueOf(balance));
    }

    private BankAccount createAccount(BigDecimal balance) {
        BankAccount account = new BankAccount();
        account.deposit(balance);
        accounts.add(account);
        return account;
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        transfer(from, to, BigDecimal.valueOf(amount));
    }

    private void transfer(BankAccount from, BankAccount to, BigDecimal amount) {
        BankAccount first = from.hashCode() < to.hashCode() ? from : to;
        BankAccount second = from.hashCode() < to.hashCode() ? to : from;

        first.getLock().writeLock().lock();
        second.getLock().writeLock().lock();
        try {
            from.withdraw(amount);
            to.deposit(amount);
        } finally {
            second.getLock().writeLock().unlock();
            first.getLock().writeLock().unlock();
        }
    }

    public BigDecimal getTotalBalance() {
        return accounts.stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }
}
