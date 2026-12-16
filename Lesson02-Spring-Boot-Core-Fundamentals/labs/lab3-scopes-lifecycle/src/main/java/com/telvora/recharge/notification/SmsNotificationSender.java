package com.telvora.recharge.notification;

import com.telvora.recharge.lifecycle.TraceLifecycle;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Sends SMS through the Telvora SMS gateway (simulated).
 * A real sender keeps an SMPP session open to the SMSC: it binds once at startup
 * and unbinds at shutdown. Those are exactly the jobs of @PostConstruct and @PreDestroy.
 */
@Component
@Primary   // default sender when several NotificationSender beans exist
@TraceLifecycle
public class SmsNotificationSender implements NotificationSender {

    private String senderId = "TELVRA";
    private boolean bound;

    public SmsNotificationSender() {
        System.out.println("[init] SmsNotificationSender created");
    }

    /** Called once, after the constructor and after all dependencies have been injected. */
    @PostConstruct
    public void bind() {
        bound = true;
        System.out.println("[lifecycle] @PostConstruct SmsNotificationSender: SMPP session bound to SMSC as " + senderId);
    }

    /** Called once, when the ApplicationContext is closed (Ctrl+C, end of a batch run, end of tests). */
    @PreDestroy
    public void unbind() {
        bound = false;
        System.out.println("[lifecycle] @PreDestroy SmsNotificationSender: SMPP session unbound");
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    @Override
    public void send(String msisdn, String message) {
        if (!bound) {
            throw new IllegalStateException("SMPP session is not bound");
        }
        System.out.println("[SMS " + senderId + " -> " + msisdn + "] " + message);
    }
}
