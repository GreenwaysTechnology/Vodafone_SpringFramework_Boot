package com.telvora.recharge;

import com.telvora.recharge.config.RechargeConfig;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.repository.SubscriberRepository;
import com.telvora.recharge.service.RechargeService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Exercise 5: retail and enterprise channels with Java configuration. */
public class JavaConfigApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Exercise 5 | retail + enterprise channels (Java config) ===");

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(RechargeConfig.class)) {

            RechargeService retail = context.getBean("retailRechargeService", RechargeService.class);
            RechargeService enterprise = context.getBean("enterpriseRechargeService", RechargeService.class);

            System.out.println("\n--- Retail channel: Arjun buys Unlimited 299 ---");
            RechargeReceipt retailReceipt = retail.recharge("9876500001", "TV-PP-299");
            System.out.println(retailReceipt.summary());

            System.out.println("\n--- Enterprise channel: corporate SIM of Kavya gets Annual 2999 ---");
            RechargeReceipt enterpriseReceipt = enterprise.recharge("9876500005", "TV-PP-2999");
            System.out.println(enterpriseReceipt.summary());

            // Proof that @Bean methods return singletons
            SubscriberRepository first = context.getBean(SubscriberRepository.class);
            SubscriberRepository second = context.getBean(RechargeConfig.class).subscriberRepository();
            System.out.println("\nSame SubscriberRepository instance? " + (first == second));
            System.out.println("Configuration class at runtime: " + context.getBean(RechargeConfig.class).getClass().getName());
        }
    }
}
