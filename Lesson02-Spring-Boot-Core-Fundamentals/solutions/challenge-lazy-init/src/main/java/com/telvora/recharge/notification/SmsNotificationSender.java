package com.telvora.recharge.notification;

import com.telvora.recharge.lifecycle.TraceLifecycle;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Sends SMS through the Telvora SMS gateway (simulated).
 * Active in every profile EXCEPT "dev": developer laptops must never text real customers.
 */
@Component
@Primary
@Profile("!dev")
@TraceLifecycle
@Lazy(false)   // Challenge: even with global lazy init, bind the SMPP session at startup (fail fast)
public class SmsNotificationSender implements NotificationSender {

    private final String senderId;
    private boolean bound;

    public SmsNotificationSender(@Value("${telvora.notification.sms.sender-id:TELVRA}") String senderId) {
        this.senderId = senderId;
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

    @Override
    public void send(String msisdn, String message) {
        if (!bound) {
            throw new IllegalStateException("SMPP session is not bound");
        }
        System.out.println("[SMS " + senderId + " -> " + msisdn + "] " + message);
    }
}
