package com.telvora.recharge;

import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.Arrays;

/** Exercise 3: one container, two differently wired RechargeService beans. */
public class XmlConfigApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Exercise 3 | retail + enterprise channels (XML) ===");

        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("recharge-beans.xml")) {

            System.out.println("Beans in the container: " + Arrays.toString(context.getBeanDefinitionNames()));

            // Two beans of the same type -> look them up by id
            RechargeService retail = context.getBean("retailRechargeService", RechargeService.class);
            RechargeService enterprise = context.getBean("enterpriseRechargeService", RechargeService.class);

            System.out.println("\n--- Retail channel: Arjun buys Unlimited 299 ---");
            RechargeReceipt retailReceipt = retail.recharge("9876500001", "TV-PP-299");
            System.out.println(retailReceipt.summary());

            System.out.println("\n--- Enterprise channel: corporate SIM of Kavya gets Annual 2999 ---");
            RechargeReceipt enterpriseReceipt = enterprise.recharge("9876500005", "TV-PP-2999");
            System.out.println(enterpriseReceipt.summary());
        }
    }
}
