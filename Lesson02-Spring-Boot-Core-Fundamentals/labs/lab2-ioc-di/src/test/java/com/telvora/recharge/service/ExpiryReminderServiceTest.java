package com.telvora.recharge.service;

import com.telvora.recharge.model.Subscriber;
import com.telvora.recharge.repository.SubscriberRepository;
import com.telvora.recharge.service.RechargeServiceTest.RecordingNotificationSender;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.telvora.recharge.model.ConnectionType.POSTPAID;
import static com.telvora.recharge.model.ConnectionType.PREPAID;
import static com.telvora.recharge.model.SubscriberStatus.ACTIVE;
import static com.telvora.recharge.model.SubscriberStatus.SUSPENDED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit test with a fixed clock and hand-made data: the result never depends on the real date. */
class ExpiryReminderServiceTest {

    /** The Telvora sample subscribers, with validity dates relative to the fixed "today" (14-Dec-2026). */
    static class SampleSubscribers implements SubscriberRepository {
        private final LocalDate today = LocalDate.of(2026, 12, 14);
        private final List<Subscriber> all = List.of(
                new Subscriber("9876500001", "Arjun Mehta", PREPAID, ACTIVE, "TV-PP-199", today.plusDays(3)),
                new Subscriber("9876500002", "Priya Sharma", PREPAID, ACTIVE, "TV-PP-299", today.plusDays(12)),
                new Subscriber("9876500003", "Rahul Verma", POSTPAID, ACTIVE, "TV-PO-499", null),
                new Subscriber("9876500004", "Sneha Iyer", PREPAID, SUSPENDED, "TV-PP-199", today.minusDays(40)),
                new Subscriber("9876500005", "Kavya Nair", PREPAID, ACTIVE, "TV-PP-719", today.plusDays(60)));

        @Override public Optional<Subscriber> findByMsisdn(String msisdn) {
            return all.stream().filter(s -> s.getMsisdn().equals(msisdn)).findFirst();
        }
        @Override public void save(Subscriber subscriber) { }
        @Override public List<Subscriber> findAll() { return all; }
    }

    private final RecordingNotificationSender email = new RecordingNotificationSender();
    private final ExpiryReminderService service =
            new ExpiryReminderService(new SampleSubscribers(), email, RechargeServiceTest.FIXED_CLOCK);

    @Test
    void remindsOnlyArjunWithinThreeDays() {
        assertEquals(1, service.sendReminders(3));
        assertTrue(email.messages.getFirst().startsWith("9876500001 | Dear Arjun Mehta, your plan TV-PP-199 expires on 17-Dec-2026"));
    }

    @Test
    void remindsArjunAndPriyaWithinFifteenDays() {
        assertEquals(2, service.sendReminders(15));   // Sneha is SUSPENDED, Rahul is POSTPAID, Kavya has 60 days
    }
}
