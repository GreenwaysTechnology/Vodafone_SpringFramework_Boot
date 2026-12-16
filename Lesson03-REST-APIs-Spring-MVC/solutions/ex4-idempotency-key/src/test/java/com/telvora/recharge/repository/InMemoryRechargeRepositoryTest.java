package com.telvora.recharge.repository;

import com.telvora.recharge.model.Channel;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.model.RechargeTransaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 8 threads x 5,000 recharges at the same time: no id is handed out twice, nothing is lost. */
class InMemoryRechargeRepositoryTest {

    @Test
    void concurrentSavesLoseNothing() throws InterruptedException {
        InMemoryRechargeRepository repository = new InMemoryRechargeRepository();
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        for (int t = 0; t < 8; t++) {
            pool.submit(() -> {
                for (int i = 0; i < 5_000; i++) {
                    long id = repository.nextId();
                    ids.add(id);
                    RechargeReceipt receipt = new RechargeReceipt("RCH-" + id, "9876500001", "TV-PP-299",
                            new BigDecimal("299.00"), LocalDate.of(2027, 1, 11), "UPI-" + id);
                    repository.save(new RechargeTransaction(id, receipt, Channel.APP, null, Instant.EPOCH));
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);

        assertEquals(40_000, ids.size());                       // every number unique
        assertEquals(40_000, repository.findAll().size());      // every recharge stored
        assertEquals(45_001, repository.nextId());              // 5001 ... 45000 were used
    }
}
