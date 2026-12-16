package org.mycompany.autospring;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Arrays;

public class ComponentScanMain {
    public static void main(String[] args) {
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        // Show which beans the scan registered
        System.out.println("Beans: " + Arrays.toString(context.getBeanDefinitionNames()));

        HelloService helloService = context.getBean(HelloService.class);
        System.out.println(helloService.sayHello());

        CustomerService customerService = context.getBean(CustomerService.class);
        System.out.println(customerService.getCustomer(101));

        OrderService orderService = context.getBean(OrderService.class);
        System.out.println(orderService.placeOrder(101, "Laptop"));
    }
}
