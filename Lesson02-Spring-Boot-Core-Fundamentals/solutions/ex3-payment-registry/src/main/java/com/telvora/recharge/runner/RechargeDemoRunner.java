package com.telvora.recharge.runner;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.payment.PaymentGatewayRegistry;
import com.telvora.recharge.service.ExpiryReminderService;
import com.telvora.recharge.service.RechargeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Runs the standard Telvora scenario once the application has started.
 * CommandLineRunner: receives the raw String[] arguments.
 */
@Component
@Order(2)
@Profile("!batch")   // web mode only: a batch run does its own job and nothing else
public class RechargeDemoRunner implements CommandLineRunner {

    private final ExpiryReminderService expiryReminderService;
    private final RechargeService rechargeService;
    private final PaymentGatewayRegistry paymentGatewayRegistry;

    public RechargeDemoRunner(ExpiryReminderService expiryReminderService, RechargeService rechargeService,
                              PaymentGatewayRegistry paymentGatewayRegistry) {
        this.expiryReminderService = expiryReminderService;
        this.rechargeService = rechargeService;
        this.paymentGatewayRegistry = paymentGatewayRegistry;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== Telvora Recharge | Lesson 02 | Exercise 3 ===");
        System.out.println("Payment methods offered in the app: " + paymentGatewayRegistry.supportedMethods());

        // Arjun's Smart 199 runs out in 3 days: he gets a reminder ...
        int reminders = expiryReminderService.sendReminders(3);
        System.out.println("Expiry reminders sent: " + reminders);

        // ... and recharges with Unlimited 299
        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
        System.out.println(receipt.summary());

        try {
            rechargeService.recharge("9876500004", "TV-PP-199");
        } catch (RechargeException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
