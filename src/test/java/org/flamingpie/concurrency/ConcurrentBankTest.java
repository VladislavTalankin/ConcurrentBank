package org.flamingpie.concurrency;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrentBankTest {

    private ConcurrentBank bank;

    @BeforeEach
    void setUp() {
        bank = new ConcurrentBank();
    }

    @Test
    void testSingleTransfer() {
        BankAccount acc1 = bank.createAccount(100);
        BankAccount acc2 = bank.createAccount(50);

        bank.transfer(acc1, acc2, 30);

        assertEquals(BigDecimal.valueOf(70).setScale(2, RoundingMode.HALF_UP), acc1.getBalance());
        assertEquals(BigDecimal.valueOf(80).setScale(2, RoundingMode.HALF_UP), acc2.getBalance());
        assertEquals(BigDecimal.valueOf(150).setScale(2, RoundingMode.HALF_UP), bank.getTotalBalance());
    }

    @Test
    void testConcurrentTransfers() throws InterruptedException {
        BankAccount acc1 = bank.createAccount(1000);
        BankAccount acc2 = bank.createAccount(1000);

        int threads = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < 100; j++) {
                        bank.transfer(acc1, acc2, 1);
                        bank.transfer(acc2, acc1, 1);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(BigDecimal.valueOf(1000).setScale(2, RoundingMode.HALF_UP), acc1.getBalance());
        assertEquals(BigDecimal.valueOf(1000).setScale(2, RoundingMode.HALF_UP), acc2.getBalance());
        assertEquals(BigDecimal.valueOf(2000).setScale(2, RoundingMode.HALF_UP), bank.getTotalBalance());
    }

    @Test
    void testTotalBalanceConsistency() {
        bank.createAccount(200);
        bank.createAccount(300);
        bank.createAccount(500);

        assertEquals(BigDecimal.valueOf(1000).setScale(2, RoundingMode.HALF_UP), bank.getTotalBalance());
    }
}