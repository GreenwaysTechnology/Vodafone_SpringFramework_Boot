package com.telvora.recharge.notification;

import org.springframework.stereotype.Component;

/** Sends e-mail to the account holder of a number (simulated). */
@Component
public class EmailNotificationSender implements NotificationSender {

    private String fromAddress = "noreply@telvora.example";

    public EmailNotificationSender() {
        System.out.println("[init] EmailNotificationSender created");
    }

    public String getFromAddress() {
        return fromAddress;
    }

    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    @Override
    public void send(String msisdn, String message) {
        System.out.println("[EMAIL " + fromAddress + " -> account of " + msisdn + "] " + message);
    }
}
