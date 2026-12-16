package com.telvora.recharge.demo;

import com.telvora.recharge.payment.UpiPaymentGateway;
import com.telvora.recharge.repository.InMemoryPlanRepository;
import com.telvora.recharge.repository.PlanRepository;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * BeanFactory vs ApplicationContext, side by side, with two Telvora beans.
 * A plain main() method: run it from the IDE, or with
 *   mvn compile exec:java "-Dexec.mainClass=com.telvora.recharge.demo.ContainerComparisonDemo"
 */
public class ContainerComparisonDemo {

    public static void main(String[] args) {
        System.out.println("--- 1. BeanFactory: the basic container ---");
        DefaultListableBeanFactory factory = new DefaultListableBeanFactory();
        factory.registerBeanDefinition("planRepository", new RootBeanDefinition(InMemoryPlanRepository.class));
        factory.registerBeanDefinition("upiPaymentGateway", new RootBeanDefinition(UpiPaymentGateway.class));
        System.out.println("Definitions registered: " + factory.getBeanDefinitionCount() + " (no object created yet)");
        PlanRepository fromFactory = factory.getBean(PlanRepository.class);   // created NOW, on first request
        System.out.println("Plans in catalogue: " + fromFactory.findAll().size());
        System.out.println("UpiPaymentGateway was never requested, so it was never created.");

        System.out.println("--- 2. ApplicationContext: the full container ---");
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(InMemoryPlanRepository.class, UpiPaymentGateway.class);
            System.out.println("Classes registered, calling refresh() ...");
            context.refresh();                                                 // ALL singletons created here
            System.out.println("refresh() done: every singleton already exists");
            PlanRepository fromContext = context.getBean(PlanRepository.class);
            System.out.println("Plans in catalogue: " + fromContext.findAll().size());
            System.out.println("Same object on every getBean()? "
                    + (fromContext == context.getBean(PlanRepository.class)));
        }
    }
}
