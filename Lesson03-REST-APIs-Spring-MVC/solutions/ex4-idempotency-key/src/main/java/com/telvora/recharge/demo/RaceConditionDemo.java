package com.telvora.recharge.demo;

import com.telvora.recharge.model.Channel;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.model.RechargeTransaction;
import com.telvora.recharge.repository.InMemoryRechargeRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 8 threads (like 8 Tomcat request threads) store 25,000 recharges each, at the same time.
 * Run it from the IDE, or:
 *   mvn compile exec:java "-Dexec.mainClass=com.telvora.recharge.demo.RaceConditionDemo"
 */
public class RaceConditionDemo {

    /** What a beginner writes: a HashMap and a long counter. */
    static class NaiveRechargeStore {
        private final Map<Long, RechargeTransaction> transactions = new HashMap<>();
        private long sequence = 5000;

        long nextId() {
            return ++sequence;             // read, add, write: two threads can read the same value
        }

        void save(RechargeTransaction t) {
            transactions.put(t.id(), t);   // HashMap is not built for concurrent writers
        }

        int size() {
            return transactions.size();
        }
    }

    static final int THREADS = 8;
    static final int PER_THREAD = 25_000;

    public static void main(String[] args) throws InterruptedException {
        NaiveRechargeStore naive = new NaiveRechargeStore();
        AtomicInteger naiveErrors = new AtomicInteger();
        run(() -> {
            try {
                long id = naive.nextId();
                naive.save(transaction(id));
            } catch (RuntimeException e) {
                naiveErrors.incrementAndGet();
            }
        });
        System.out.println("HashMap + long++          : " + THREADS * PER_THREAD + " recharges -> "
                + naive.size() + " stored, " + (THREADS * PER_THREAD - naive.size()) + " lost"
                + (naiveErrors.get() > 0 ? ", " + naiveErrors.get() + " exceptions" : ""));

        InMemoryRechargeRepository safe = new InMemoryRechargeRepository();
        run(() -> {
            long id = safe.nextId();
            safe.save(transaction(id));
        });
        System.out.println("ConcurrentHashMap + Atomic: " + THREADS * PER_THREAD + " recharges -> "
                + safe.findAll().size() + " stored, " + (THREADS * PER_THREAD - safe.findAll().size()) + " lost");
    }

    private static void run(Runnable oneRecharge) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        for (int t = 0; t < THREADS; t++) {
            pool.submit(() -> {
                for (int i = 0; i < PER_THREAD; i++) {
                    oneRecharge.run();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
    }

    private static RechargeTransaction transaction(long id) {
        RechargeReceipt receipt = new RechargeReceipt("RCH-" + id, "9876500001", "TV-PP-299",
                new BigDecimal("299.00"), LocalDate.of(2027, 1, 11), "UPI-" + id);
        return new RechargeTransaction(id, receipt, Channel.APP, null, Instant.EPOCH);
    }
}
