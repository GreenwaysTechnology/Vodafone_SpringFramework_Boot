package com.telvora.recharge;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.notification.SmsNotificationSender;
import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.WalletPaymentGateway;
import com.telvora.recharge.repository.InMemoryPlanRepository;
import com.telvora.recharge.repository.InMemorySubscriberRepository;
import com.telvora.recharge.repository.PlanRepository;
import com.telvora.recharge.repository.SubscriberRepository;
import com.telvora.recharge.service.RechargeService;

/**
 * Lab 1 - Part B: dependency injection done BY HAND.
 *
 * main() is the "composition root": the only place that knows the concrete classes.
 * RechargeService just receives what it needs through its constructor.
 */
public class ManualWiringApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Exercise 2 | manual DI with Telvora Wallet ===");

        // 1. Create the collaborators (WE are the container here)
        SubscriberRepository subscriberRepository = new InMemorySubscriberRepository();
        PlanRepository planRepository = new InMemoryPlanRepository();
        PaymentGateway paymentGateway = new WalletPaymentGateway();   // Exercise 2: the ONLY line that changed
        NotificationSender notificationSender = new SmsNotificationSender();

        // 2. Inject them through the constructor
        RechargeService rechargeService = new RechargeService(
                subscriberRepository, planRepository, paymentGateway, notificationSender);

        // 3. Use the service
        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
        System.out.println(receipt.summary());

        try {
            rechargeService.recharge("9876500004", "TV-PP-199");
        } catch (RechargeException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
