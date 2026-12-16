package com.telvora.recharge.coupled;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.ConnectionType;
import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.model.Subscriber;
import com.telvora.recharge.model.SubscriberStatus;
import com.telvora.recharge.notification.SmsNotificationSender;
import com.telvora.recharge.payment.PaymentResult;
import com.telvora.recharge.payment.WalletPaymentGateway;
import com.telvora.recharge.repository.InMemoryPlanRepository;
import com.telvora.recharge.repository.InMemorySubscriberRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * BEFORE: how the legacy TBS code was written.
 *
 * The service CREATES its own collaborators with 'new' and uses CONCRETE classes.
 * It is welded to UPI and SMS: changing either one means editing, recompiling,
 * retesting and redeploying this class.
 */
public class TightlyCoupledRechargeService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

    private final InMemorySubscriberRepository subscriberRepository = new InMemorySubscriberRepository();
    private final InMemoryPlanRepository planRepository = new InMemoryPlanRepository();
    private final WalletPaymentGateway paymentGateway = new WalletPaymentGateway();    // Exercise 2: edited, recompiled, retested
    private final SmsNotificationSender notificationSender = new SmsNotificationSender(); // hard-wired!
    private final AtomicLong transactionSequence = new AtomicLong(5000);

    public RechargeReceipt recharge(String msisdn, String planCode) {
        Subscriber subscriber = subscriberRepository.findByMsisdn(msisdn)
                .orElseThrow(() -> new RechargeException("Subscriber " + msisdn + " not found"));
        if (subscriber.getConnectionType() != ConnectionType.PREPAID) {
            throw new RechargeException("Recharge not allowed: " + msisdn + " is a POSTPAID connection");
        }
        if (subscriber.getStatus() != SubscriberStatus.ACTIVE) {
            throw new RechargeException("Recharge not allowed: " + msisdn + " is " + subscriber.getStatus());
        }
        RechargePlan plan = planRepository.findByCode(planCode)
                .orElseThrow(() -> new RechargeException("Unknown plan code: " + planCode));

        PaymentResult payment = paymentGateway.charge(msisdn, plan.price());
        if (!payment.success()) {
            throw new RechargeException("Payment failed for " + msisdn + ": " + payment.message());
        }

        LocalDate validTill = LocalDate.now().plusDays(plan.validityDays());
        subscriber.activatePlan(plan.planCode(), validTill);
        subscriberRepository.save(subscriber);

        String transactionId = "RCH-" + transactionSequence.incrementAndGet();
        notificationSender.send(msisdn, "Dear " + subscriber.getName() + ", recharge of Rs." + plan.price()
                + " for " + plan.name() + " is successful. Valid till " + validTill.format(DATE)
                + ". Txn " + transactionId);

        return new RechargeReceipt(transactionId, msisdn, plan.planCode(), plan.price(),
                validTill, payment.reference());
    }
}
