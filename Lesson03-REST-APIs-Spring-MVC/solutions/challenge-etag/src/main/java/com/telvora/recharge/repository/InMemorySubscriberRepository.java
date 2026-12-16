package com.telvora.recharge.repository;

import com.telvora.recharge.model.Subscriber;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Thread-safe subscriber store, keyed by MSISDN. It starts EMPTY:
 * the sample subscribers are loaded at startup by SampleDataLoader (an ApplicationRunner).
 */
@Repository
public class InMemorySubscriberRepository implements SubscriberRepository {

    private final ConcurrentMap<String, Subscriber> store = new ConcurrentHashMap<>();

    public InMemorySubscriberRepository() {
        System.out.println("[init] InMemorySubscriberRepository created (empty)");
    }

    @Override
    public Optional<Subscriber> findByMsisdn(String msisdn) {
        return Optional.ofNullable(store.get(msisdn));
    }

    @Override
    public void save(Subscriber subscriber) {
        store.put(subscriber.getMsisdn(), subscriber);
    }

    @Override
    public List<Subscriber> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Subscriber::getMsisdn)).toList();
    }
}
