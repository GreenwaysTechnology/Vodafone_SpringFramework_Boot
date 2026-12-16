package com.telvora.recharge.notification;

/** Sends a customer notification (SMS, e-mail, push ...). */
public interface NotificationSender {

    void send(String msisdn, String message);
}
