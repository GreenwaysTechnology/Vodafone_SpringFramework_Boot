package com.telvora.recharge.config;

import com.telvora.recharge.model.Subscriber;
import com.telvora.recharge.repository.SubscriberRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static com.telvora.recharge.model.ConnectionType.POSTPAID;
import static com.telvora.recharge.model.ConnectionType.PREPAID;
import static com.telvora.recharge.model.SubscriberStatus.ACTIVE;
import static com.telvora.recharge.model.SubscriberStatus.SUSPENDED;

/**
 * Seeds the canonical Telvora subscribers when the application has started.
 * An ApplicationRunner (not @PostConstruct) because it uses two other beans, the repository
 * and the Clock, and must run before the other runners: @Order(0).
 * Validity dates are relative to "today" from the injected Clock.
 */
@Component
@Order(0)
public class SampleDataLoader implements ApplicationRunner {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

    private final SubscriberRepository subscriberRepository;
    private final Clock clock;

    public SampleDataLoader(SubscriberRepository subscriberRepository, Clock clock) {
        this.subscriberRepository = subscriberRepository;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        LocalDate today = LocalDate.now(clock);
        int count = seed(subscriberRepository, today);
        System.out.println("[seed] " + count + " sample subscribers loaded (today is " + today.format(DATE) + ")");
    }

    /** Also used by unit tests, which have no Spring context. */
    public static int seed(SubscriberRepository repository, LocalDate today) {
        List<Subscriber> subscribers = List.of(
                new Subscriber("9876500001", "Arjun Mehta", PREPAID, ACTIVE, "TV-PP-199", today.plusDays(3)),
                new Subscriber("9876500002", "Priya Sharma", PREPAID, ACTIVE, "TV-PP-299", today.plusDays(12)),
                new Subscriber("9876500003", "Rahul Verma", POSTPAID, ACTIVE, "TV-PO-499", null),
                new Subscriber("9876500004", "Sneha Iyer", PREPAID, SUSPENDED, "TV-PP-199", today.minusDays(40)),
                new Subscriber("9876500005", "Kavya Nair", PREPAID, ACTIVE, "TV-PP-719", today.plusDays(60)));
        subscribers.forEach(repository::save);
        return subscribers.size();
    }
}
