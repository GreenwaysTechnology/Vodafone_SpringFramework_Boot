package com.telvora.recharge.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/** Prints what Spring Boot built for us: the container type, the bean count and our own beans. */
@Component
@Order(1)
@Profile("demo")     // console demo only: from Lesson 03 the service is driven through its REST API
public class ContextReportRunner implements CommandLineRunner {

    private final ApplicationContext context;

    public ContextReportRunner(ApplicationContext context) {   // the container can inject itself
        this.context = context;
    }

    @Override
    public void run(String... args) {
        List<String> telvoraBeans = Arrays.stream(context.getBeanDefinitionNames())
                .filter(this::isTelvoraBean)
                .sorted()
                .toList();

        System.out.println("=== Telvora | container report ===");
        System.out.println("ApplicationContext : " + context.getClass().getSimpleName());
        System.out.println("BeanFactory inside : "
                + ((ConfigurableApplicationContext) context).getBeanFactory().getClass().getSimpleName());
        System.out.println("Beans in container : " + context.getBeanDefinitionCount());
        System.out.println("Telvora beans (" + telvoraBeans.size() + ")  : " + String.join(", ", telvoraBeans));
    }

    private boolean isTelvoraBean(String name) {
        Class<?> type = context.getType(name);
        return type != null && type.getPackageName().startsWith("com.telvora");
    }
}
