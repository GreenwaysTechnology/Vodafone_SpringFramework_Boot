package com.telvora.recharge.service;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.ConnectionType;
import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.model.Subscriber;
import com.telvora.recharge.model.SubscriberStatus;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.PaymentResult;
import com.telvora.recharge.repository.PlanRepository;
import com.telvora.recharge.repository.SubscriberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Orchestrates a prepaid recharge.
 * It depends ONLY on interfaces; somebody else decides which implementations it gets.
 */
@Service
public class RechargeService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

    private final SubscriberRepository subscriberRepository;
    private final PlanRepository planRepository;
    private final PaymentGateway paymentGateway;
    private final NotificationSender notificationSender;
    private final AtomicLong transactionSequence = new AtomicLong(5000);

    @Autowired   // Spring 2.5 style; optional since Spring 4.3 when there is only one constructor
    public RechargeService(SubscriberRepository subscriberRepository,
                           PlanRepository planRepository,
                           @Qualifier("walletPaymentGateway") PaymentGateway paymentGateway,   // Exercise 4
                           @Qualifier("smsNotificationSender") NotificationSender notificationSender) {
        this.subscriberRepository = subscriberRepository;
        this.planRepository = planRepository;
        this.paymentGateway = paymentGateway;
        this.notificationSender = notificationSender;
        System.out.println("[init] RechargeService created with "
                + paymentGateway.getClass().getSimpleName() + " and "
                + notificationSender.getClass().getSimpleName());
    }

    public RechargeReceipt recharge(String msisdn, String planCode) {
        // 1. Validate the subscriber
        Subscriber subscriber = subscriberRepository.findByMsisdn(msisdn)
                .orElseThrow(() -> new RechargeException("Subscriber " + msisdn + " not found"));
        if (subscriber.getConnectionType() != ConnectionType.PREPAID) {
            throw new RechargeException("Recharge not allowed: " + msisdn + " is a POSTPAID connection");
        }
        if (subscriber.getStatus() != SubscriberStatus.ACTIVE) {
            throw new RechargeException("Recharge not allowed: " + msisdn + " is " + subscriber.getStatus());
        }

        // 2. Look up the plan in the catalogue
        RechargePlan plan = planRepository.findByCode(planCode)
                .orElseThrow(() -> new RechargeException("Unknown plan code: " + planCode));

        // 3. Collect the payment
        PaymentResult payment = paymentGateway.charge(msisdn, plan.price());
        if (!payment.success()) {
            throw new RechargeException("Payment failed for " + msisdn + ": " + payment.message());
        }

        // 4. Apply the plan benefits
        LocalDate validTill = LocalDate.now().plusDays(plan.validityDays());
        subscriber.activatePlan(plan.planCode(), validTill);
        subscriberRepository.save(subscriber);

        // 5. Notify the customer
        String transactionId = "RCH-" + transactionSequence.incrementAndGet();
        notificationSender.send(msisdn, "Dear " + subscriber.getName() + ", recharge of Rs." + plan.price()
                + " for " + plan.name() + " is successful. Valid till " + validTill.format(DATE)
                + ". Txn " + transactionId);

        return new RechargeReceipt(transactionId, msisdn, plan.planCode(), plan.price(),
                validTill, payment.reference());
    }
}
