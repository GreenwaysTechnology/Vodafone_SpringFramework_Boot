package com.telvora.recharge.api;

import com.telvora.recharge.exception.TooManyRechargesException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Exercise 5: a fraud-control rule from Telvora's risk team. One number may be recharged at most
 * N times per day (India time). Counters live in a ConcurrentHashMap keyed by "msisdn|date";
 * computeIfAbsent + incrementAndGet are atomic, so parallel requests cannot slip through.
 * (Counters of past days are never removed: fine for a lab, a cache with expiry in production.)
 */
@Component
public class RechargeLimiter {

    private final int maxPerDay;
    private final Clock clock;
    private final ConcurrentMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    public RechargeLimiter(@Value("${telvora.recharge.max-recharges-per-day:3}") int maxPerDay, Clock clock) {
        this.maxPerDay = maxPerDay;
        this.clock = clock;
    }

    public void acquire(String msisdn) {
        LocalDate today = LocalDate.now(clock);
        int attempt = counters.computeIfAbsent(msisdn + "|" + today, key -> new AtomicInteger()).incrementAndGet();
        if (attempt > maxPerDay) {
            ZonedDateTime now = ZonedDateTime.now(clock);
            long secondsToMidnight = Duration.between(now, today.plusDays(1).atStartOfDay(now.getZone())).toSeconds();
            throw new TooManyRechargesException(msisdn, maxPerDay, secondsToMidnight);
        }
    }
}
