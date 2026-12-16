package com.telvora.recharge;

import com.telvora.recharge.config.RechargeConfig;
import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Arrays;

/** Lab 4: no XML at all - the container is configured by a Java class. */
public class JavaConfigApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Lab 4 | Java-based configuration ===");

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(RechargeConfig.class)) {

            String[] ourBeans = Arrays.stream(context.getBeanDefinitionNames())
                    .filter(name -> !name.startsWith("org.springframework"))
                    .toArray(String[]::new);
            System.out.println("Beans in the container: " + Arrays.toString(ourBeans));

            // Type-safe lookup: no bean-name strings needed
            RechargeService rechargeService = context.getBean(RechargeService.class);

            RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
            System.out.println(receipt.summary());

            try {
                rechargeService.recharge("9876500004", "TV-PP-199");
            } catch (RechargeException e) {
                System.out.println("Rejected: " + e.getMessage());
            }
        }
    }
}
