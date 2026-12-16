package com.telvora.recharge.repository;

import com.telvora.recharge.model.Subscriber;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.telvora.recharge.model.ConnectionType.POSTPAID;
import static com.telvora.recharge.model.ConnectionType.PREPAID;
import static com.telvora.recharge.model.SubscriberStatus.ACTIVE;
import static com.telvora.recharge.model.SubscriberStatus.SUSPENDED;

/** Subscriber store seeded with the canonical Telvora sample data. */
@Repository
public class InMemorySubscriberRepository implements SubscriberRepository {

    private final Map<String, Subscriber> store = new LinkedHashMap<>();

    public InMemorySubscriberRepository() {
        LocalDate today = LocalDate.now();
        add(new Subscriber("9876500001", "Arjun Mehta", PREPAID, ACTIVE, "TV-PP-199", today.plusDays(3)));
        add(new Subscriber("9876500002", "Priya Sharma", PREPAID, ACTIVE, "TV-PP-299", today.plusDays(12)));
        add(new Subscriber("9876500003", "Rahul Verma", POSTPAID, ACTIVE, "TV-PO-499", null));
        add(new Subscriber("9876500004", "Sneha Iyer", PREPAID, SUSPENDED, "TV-PP-199", today.minusDays(40)));
        add(new Subscriber("9876500005", "Kavya Nair", PREPAID, ACTIVE, "TV-PP-719", today.plusDays(60)));
        System.out.println("[init] InMemorySubscriberRepository created with " + store.size() + " subscribers");
    }

    private void add(Subscriber subscriber) {
        store.put(subscriber.getMsisdn(), subscriber);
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
        return new ArrayList<>(store.values());
    }
}
