package com.vodofone.spring.javaconfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderConfig {

//    <bean id="orderService" class="com.vodofone.spring.javaconfig.OrderService"/>
    @Bean
    public OrderService orderService(){
        // CustomerService is defined in CustomerConfig; Spring injects it
        // into OrderService's @Autowired field after creating this object.
        return new OrderService();
    }
}
