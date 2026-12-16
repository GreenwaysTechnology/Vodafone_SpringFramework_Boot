package com.telvora.recharge.service;

import com.telvora.recharge.audit.RechargeAuditTrail;
import com.telvora.recharge.config.RechargeProperties;
import com.telvora.recharge.config.SampleDataLoader;
import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.PaymentResult;
import com.telvora.recharge.repository.InMemoryPlanRepository;
import com.telvora.recharge.repository.InMemoryRechargeRepository;
import com.telvora.recharge.repository.InMemorySubscriberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A plain unit test: no Spring container at all.
 * Constructor injection lets us hand RechargeService fakes and a FIXED clock.
 * Outside the container nobody calls @PostConstruct, so the test calls loadCatalogue() itself.
 */
class RechargeServiceTest {

    /** 14-Dec-2026, 10:00 in India: "today" never changes inside this test. */
    static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-14T04:30:00Z"), ZoneId.of("Asia/Kolkata"));

    /** Fake gateway: never touches real money; can be told to decline. */
    static class FakePaymentGateway implements PaymentGateway {
        boolean approve = true;
        int calls;

        @Override
        public PaymentResult charge(String msisdn, BigDecimal amount) {
            calls++;
            return approve ? PaymentResult.approved("TEST-1") : PaymentResult.declined("Insufficient funds");
        }
    }

    /** Fake sender: records messages instead of sending them. */
    static class RecordingNotificationSender implements NotificationSender {
        final List<String> messages = new ArrayList<>();

        @Override
        public void send(String msisdn, String message) {
            messages.add(msisdn + " | " + message);
        }
    }

    /** Stands in for the container: hands out a NEW audit trail on every call, and remembers them. */
    static class AuditTrails implements ObjectProvider<RechargeAuditTrail> {
        final List<RechargeAuditTrail> created = new ArrayList<>();

        @Override
        public RechargeAuditTrail getObject() {
            RechargeAuditTrail trail = new RechargeAuditTrail();
            created.add(trail);
            return trail;
        }
    }

    /** The repository starts empty since Lesson 03: seed it like SampleDataLoader does at startup. */
    static InMemorySubscriberRepository seededSubscribers() {
        InMemorySubscriberRepository subscribers = new InMemorySubscriberRepository();
        SampleDataLoader.seed(subscribers, LocalDate.of(2026, 12, 14));
        return subscribers;
    }

    static InMemoryPlanRepository loadedPlans() {
        InMemoryPlanRepository plans = new InMemoryPlanRepository();
        plans.loadCatalogue();   // what the container would do for us
        return plans;
    }

    /** Configuration is just a record: build it by hand, no YAML needed in a unit test. */
    static RechargeProperties properties(boolean offerEnabled) {
        return new RechargeProperties("RCH",
                new RechargeProperties.Offer(offerEnabled, "Diwali Dhamaka", 2, List.of("TV-PP-299", "TV-PP-719")));
    }

    private final FakePaymentGateway payments = new FakePaymentGateway();
    private final RecordingNotificationSender notifications = new RecordingNotificationSender();
    private final AuditTrails auditTrails = new AuditTrails();
    private final RechargeService rechargeService = new RechargeService(
            seededSubscribers(), loadedPlans(), payments, notifications, FIXED_CLOCK, auditTrails, properties(false),
            new InMemoryRechargeRepository());

    @Test
    void rechargesActivePrepaidSubscriber() {
        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");

        assertEquals("RCH-5001", receipt.transactionId());
        assertEquals(LocalDate.of(2027, 1, 11), receipt.validTill());   // 14-Dec-2026 + 28 days, every time
        assertEquals("TEST-1", receipt.paymentReference());
        assertEquals(1, notifications.messages.size());
    }

    @Test
    void rejectsSuspendedSubscriberWithoutCharging() {
        RechargeException ex = assertThrows(RechargeException.class,
                () -> rechargeService.recharge("9876500004", "TV-PP-199"));

        assertEquals("Recharge not allowed: 9876500004 is SUSPENDED", ex.getMessage());
        assertEquals(0, payments.calls);
    }

    @Test
    void rejectsPostpaidNumber() {
        RechargeException ex = assertThrows(RechargeException.class,
                () -> rechargeService.recharge("9876500003", "TV-PP-299"));

        assertTrue(ex.getMessage().contains("POSTPAID"));
    }

    @Test
    void doesNotNotifyWhenPaymentIsDeclined() {
        payments.approve = false;

        assertThrows(RechargeException.class, () -> rechargeService.recharge("9876500001", "TV-PP-299"));
        assertTrue(notifications.messages.isEmpty());
    }

    @Test
    void everyRechargeGetsItsOwnAuditTrail() {
        rechargeService.recharge("9876500001", "TV-PP-299");
        assertThrows(RechargeException.class, () -> rechargeService.recharge("9876500004", "TV-PP-199"));

        assertEquals(2, auditTrails.created.size());
        assertEquals("COMPLETED RCH-5001", auditTrails.created.get(0).getSteps().getLast());
        assertEquals(1, auditTrails.created.get(1).getSteps().size());   // only the REJECTED step
    }

    @Test
    void addsFestivalBonusWhenOfferIsEnabled() {
        RechargeService withOffer = new RechargeService(seededSubscribers(), loadedPlans(),
                payments, notifications, FIXED_CLOCK, auditTrails, properties(true), new InMemoryRechargeRepository());

        withOffer.recharge("9876500001", "TV-PP-299");

        assertTrue(notifications.messages.getFirst().endsWith("Diwali Dhamaka: +2 GB bonus data"));
    }
}
