package com.telvora.recharge.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Developer-laptop stand-in for SMS: prints the message, delivers nothing.
 * Exists only when the "dev" profile is active, so it never meets SmsNotificationSender:
 * there is always exactly one @Primary NotificationSender.
 */
@Component
@Primary
@Profile("dev")
public class SandboxNotificationSender implements NotificationSender {

    public SandboxNotificationSender() {
        System.out.println("[init] SandboxNotificationSender created (dev profile: no real SMS)");
    }

    @Override
    public void send(String msisdn, String message) {
        System.out.println("[SMS-SANDBOX -> " + msisdn + "] (not delivered) " + message);
    }
}
