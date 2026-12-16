package com.telvora.recharge.repository;

import com.telvora.recharge.model.RechargeTransaction;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory store. Tomcat serves each HTTP request on its own thread (200 by default),
 * so two recharges can arrive at exactly the same moment:
 *   - AtomicLong.incrementAndGet() hands out every number exactly once, without locks;
 *   - ConcurrentHashMap allows many threads to read and write at the same time without corrupting the map.
 */
@Repository
public class InMemoryRechargeRepository implements RechargeRepository {

    private final ConcurrentMap<Long, RechargeTransaction> transactions = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(5000);

    @Override
    public long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public void save(RechargeTransaction transaction) {
        transactions.put(transaction.id(), transaction);
    }

    @Override
    public Optional<RechargeTransaction> findById(long id) {
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<RechargeTransaction> findByMsisdn(String msisdn) {
        return transactions.values().stream()
                .filter(t -> t.receipt().msisdn().equals(msisdn))
                .sorted(Comparator.comparingLong(RechargeTransaction::id).reversed())
                .toList();
    }

    @Override
    public List<RechargeTransaction> findAll() {
        return transactions.values().stream()
                .sorted(Comparator.comparingLong(RechargeTransaction::id).reversed())
                .toList();
    }
}
