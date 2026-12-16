package com.telvora.recharge.service;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.PaymentResult;
import com.telvora.recharge.repository.InMemoryPlanRepository;
import com.telvora.recharge.repository.InMemorySubscriberRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Because RechargeService depends on interfaces, we can test it with FAKES:
 * no application server, no payment provider, no SMS gateway.
 * (Try writing this test for TightlyCoupledRechargeService - you cannot.)
 */
class RechargeServiceTest {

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

    private final FakePaymentGateway payments = new FakePaymentGateway();
    private final RecordingNotificationSender notifications = new RecordingNotificationSender();
    private final RechargeService rechargeService = new RechargeService(
            new InMemorySubscriberRepository(), new InMemoryPlanRepository(), payments, notifications);

    @Test
    void rechargesActivePrepaidSubscriber() {
        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");

        assertEquals("TV-PP-299", receipt.planCode());
        assertEquals(LocalDate.now().plusDays(28), receipt.validTill());
        assertEquals("TEST-1", receipt.paymentReference());
        assertEquals(1, notifications.messages.size());
    }

    @Test
    void rejectsSuspendedSubscriberWithoutCharging() {
        RechargeException ex = assertThrows(RechargeException.class,
                () -> rechargeService.recharge("9876500004", "TV-PP-199"));

        assertTrue(ex.getMessage().contains("SUSPENDED"));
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
}
