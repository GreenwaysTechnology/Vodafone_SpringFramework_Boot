package com.telvora.recharge.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Sends SMS through the Telvora SMS gateway (simulated). */
@Component
@Primary   // default sender when several NotificationSender beans exist
public class SmsNotificationSender implements NotificationSender {

    private String senderId = "TELVRA";

    public SmsNotificationSender() {
        System.out.println("[init] SmsNotificationSender created");
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    @Override
    public void send(String msisdn, String message) {
        System.out.println("[SMS " + senderId + " -> " + msisdn + "] " + message);
    }
}
