package com.telvora.recharge;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.Arrays;

/** Lab 2: the Spring container builds and wires our objects from recharge-beans.xml. */
public class XmlConfigApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Lab 2 | Spring XML configuration ===");

        // 1. Start the IoC container: it reads the XML and creates every singleton bean
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("recharge-beans.xml")) {

            System.out.println("Beans in the container: " + Arrays.toString(context.getBeanDefinitionNames()));

            // 2. Ask the container for a fully wired service
            RechargeService rechargeService = context.getBean("rechargeService", RechargeService.class);

            // 3. Use it - exactly the same business code as Lab 1
            RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
            System.out.println(receipt.summary());

            try {
                rechargeService.recharge("9876500004", "TV-PP-199");
            } catch (RechargeException e) {
                System.out.println("Rejected: " + e.getMessage());
            }
        } // 4. try-with-resources closes the container (destroys the singletons)
    }
}
