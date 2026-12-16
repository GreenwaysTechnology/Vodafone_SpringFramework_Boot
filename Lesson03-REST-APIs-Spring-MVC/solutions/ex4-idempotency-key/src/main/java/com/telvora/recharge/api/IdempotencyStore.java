package com.telvora.recharge.api;

import com.telvora.recharge.exception.IdempotencyConflictException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Exercise 4: remembers which Idempotency-Key produced which recharge, so a retried request
 * (the app timed out, the user tapped twice) never charges the customer a second time.
 * putIfAbsent is atomic: when two requests with the same key arrive together, exactly one wins.
 */
@Component
public class IdempotencyStore {

    private static final class Entry {
        private final String fingerprint;      // what was requested: msisdn|planCode
        private volatile Long transactionId;   // set once the recharge has succeeded

        private Entry(String fingerprint) {
            this.fingerprint = fingerprint;
        }
    }

    private final ConcurrentMap<String, Entry> entries = new ConcurrentHashMap<>();

    /**
     * @return empty if the caller now owns the key and must perform the recharge,
     *         or the id of the recharge that this key already produced
     */
    public Optional<Long> claim(String key, String fingerprint) {
        Entry existing = entries.putIfAbsent(key, new Entry(fingerprint));
        if (existing == null) {
            return Optional.empty();
        }
        if (!existing.fingerprint.equals(fingerprint)) {
            throw new IdempotencyConflictException("Idempotency-Key " + key + " was already used for a different recharge");
        }
        if (existing.transactionId == null) {
            throw new IdempotencyConflictException("A recharge with Idempotency-Key " + key + " is still being processed");
        }
        return Optional.of(existing.transactionId);
    }

    public void complete(String key, long transactionId) {
        entries.get(key).transactionId = transactionId;
    }

    /** The recharge failed: forget the key, so that the client may retry with it. */
    public void release(String key) {
        entries.remove(key);
    }
}
