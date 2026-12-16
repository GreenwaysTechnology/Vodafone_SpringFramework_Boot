package com.telvora.recharge;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.Arrays;

/** Lab 3: beans are discovered by component scanning; wiring is done by @Autowired. */
public class AnnotationConfigApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Exercise 4 | annotations with Telvora Wallet ===");

        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("recharge-context.xml")) {

            String[] ourBeans = Arrays.stream(context.getBeanDefinitionNames())
                    .filter(name -> !name.startsWith("org.springframework"))
                    .toArray(String[]::new);
            System.out.println("Beans in the container: " + Arrays.toString(ourBeans));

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
