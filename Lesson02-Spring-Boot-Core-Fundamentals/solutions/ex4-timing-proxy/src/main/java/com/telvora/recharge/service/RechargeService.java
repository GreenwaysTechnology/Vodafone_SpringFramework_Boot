package com.telvora.recharge.service;

import com.telvora.recharge.audit.RechargeAuditTrail;
import com.telvora.recharge.config.RechargeProperties;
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
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Orchestrates a prepaid recharge.
 * A singleton: ONE instance serves every recharge, so it must not keep per-recharge state.
 * Per-recharge state lives in a prototype RechargeAuditTrail, fetched fresh for each call.
 * Business settings (transaction prefix, festival offer) come from RechargeProperties.
 */
@Service
public class RechargeService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

    private final SubscriberRepository subscriberRepository;
    private final PlanRepository planRepository;
    private final PaymentGateway paymentGateway;          // @Primary: UpiPaymentGateway
    private final NotificationSender notificationSender;  // @Primary: SmsNotificationSender
    private final Clock clock;                            // @Bean from RechargeConfig
    private final ObjectProvider<RechargeAuditTrail> auditTrails;   // hands out NEW prototype instances
    private final RechargeProperties properties;          // telvora.recharge.* from application.yml
    private final AtomicLong transactionSequence = new AtomicLong(5000);

    public RechargeService(SubscriberRepository subscriberRepository,
                           PlanRepository planRepository,
                           PaymentGateway paymentGateway,
                           NotificationSender notificationSender,
                           Clock clock,
                           ObjectProvider<RechargeAuditTrail> auditTrails,
                           RechargeProperties properties) {
        this.subscriberRepository = subscriberRepository;
        this.planRepository = planRepository;
        this.paymentGateway = paymentGateway;
        this.notificationSender = notificationSender;
        this.clock = clock;
        this.auditTrails = auditTrails;
        this.properties = properties;
        System.out.println("[init] RechargeService created with "
                + paymentGateway.getClass().getSimpleName() + " and "
                + notificationSender.getClass().getSimpleName());
    }

    public RechargeReceipt recharge(String msisdn, String planCode) {
        RechargeAuditTrail audit = auditTrails.getObject();   // a fresh trail for THIS recharge
        audit.start(msisdn, planCode);
        try {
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
            audit.record("VALIDATED");

            // 3. Collect the payment
            PaymentResult payment = paymentGateway.charge(msisdn, plan.price());
            if (!payment.success()) {
                throw new RechargeException("Payment failed for " + msisdn + ": " + payment.message());
            }
            audit.record("PAID " + payment.reference());

            // 4. Apply the plan benefits ("today" comes from the injected Clock)
            LocalDate validTill = LocalDate.now(clock).plusDays(plan.validityDays());
            subscriber.activatePlan(plan.planCode(), validTill);
            subscriberRepository.save(subscriber);
            audit.record("APPLIED");

            // 5. Notify the customer (plus the festival offer, if configured for this plan)
            String transactionId = properties.transactionPrefix() + "-" + transactionSequence.incrementAndGet();
            String message = "Dear " + subscriber.getName() + ", recharge of Rs." + plan.price()
                    + " for " + plan.name() + " is successful. Valid till " + validTill.format(DATE)
                    + ". Txn " + transactionId;
            RechargeProperties.Offer offer = properties.offer();
            if (offer.appliesTo(plan.planCode())) {
                message += ". " + offer.name() + ": +" + offer.bonusDataGb() + " GB bonus data";
                audit.record("OFFER " + offer.name());
            }
            notificationSender.send(msisdn, message);
            audit.record("NOTIFIED");

            audit.completed(transactionId);
            return new RechargeReceipt(transactionId, msisdn, plan.planCode(), plan.price(),
                    validTill, payment.reference());
        } catch (RechargeException e) {
            audit.rejected(e.getMessage());
            throw e;
        }
    }
}
