package com.telvora.recharge.config;

import com.telvora.recharge.notification.EmailNotificationSender;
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

/** Exercise 5 solution: the XML of Exercise 3, rewritten as Java configuration. */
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
    public NotificationSender emailNotificationSender() {
        EmailNotificationSender sender = new EmailNotificationSender();
        sender.setFromAddress("billing@telvora.example");
        return sender;
    }

    @Bean
    public RechargeService retailRechargeService() {
        return new RechargeService(subscriberRepository(), planRepository(),
                upiPaymentGateway(), smsNotificationSender());
    }

    @Bean
    public RechargeService enterpriseRechargeService() {
        // subscriberRepository() is called a SECOND time here, yet no second repository is created:
        // Spring subclasses this @Configuration class (CGLIB) and returns the existing singleton.
        return new RechargeService(subscriberRepository(), planRepository(),
                cardPaymentGateway(), emailNotificationSender());
    }
}
