package com.telvora.recharge.config;

import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.notification.SmsNotificationSender;
import com.telvora.recharge.payment.CardPaymentGateway;
import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.UpiPaymentGateway;
import com.telvora.recharge.repository.InMemoryPlanRepository;
import com.telvora.recharge.repository.InMemorySubscriberRepository;
import com.telvora.recharge.repository.PlanRepository;
import com.telvora.recharge.repository.SubscriberRepository;
import com.telvora.recharge.service.RechargeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Java-based configuration (Spring 3.0+): the same wiring as recharge-beans.xml,
 * but type-safe, refactor-friendly and debuggable. Domain classes stay plain POJOs.
 */
@Configuration
public class RechargeConfig {

    @Bean
    public SubscriberRepository subscriberRepository() {
        return new InMemorySubscriberRepository();
    }

    @Bean
    public PlanRepository planRepository() {
        return new InMemoryPlanRepository();
    }

    @Bean
    public PaymentGateway upiPaymentGateway() {
        return new UpiPaymentGateway();
    }

    @Bean
    public PaymentGateway cardPaymentGateway() {
        return new CardPaymentGateway();
    }

    @Bean
    public NotificationSender smsNotificationSender() {
        SmsNotificationSender sender = new SmsNotificationSender();
        sender.setSenderId("TELVRA");
        return sender;
    }

    @Bean
    public RechargeService rechargeService() {
        // Calling another @Bean method returns the container's singleton, not a new object
        return new RechargeService(subscriberRepository(), planRepository(),
                upiPaymentGateway(), smsNotificationSender());
    }
}
