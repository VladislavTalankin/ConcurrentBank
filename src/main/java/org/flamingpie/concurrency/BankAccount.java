package org.flamingpie.concurrency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BankAccount {

    private final UUID id = UUID.randomUUID();
    private BigDecimal balance = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void withdraw(BigDecimal amount) {
        if (amount == null)
            throw new IllegalArgumentException("Amount is null");

        lock.writeLock().lock();
        try {
            balance = balance.subtract(amount);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void deposit(BigDecimal amount) {
        if (amount == null)
            throw new IllegalArgumentException("Amount is null");

        lock.writeLock().lock();
        try {
            balance = balance.add(amount);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public BigDecimal getBalance() {
        lock.readLock().lock();
        try {
            return balance;
        } finally {
            lock.readLock().unlock();
        }
    }

    public UUID getId() {
        return id;
    }

    public ReentrantReadWriteLock getLock() {
        return lock;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof BankAccount other))
            return false;
        return Objects.equals(getId(), other.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }
}
