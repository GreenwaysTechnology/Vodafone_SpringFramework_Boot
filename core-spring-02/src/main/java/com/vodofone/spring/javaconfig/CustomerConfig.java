package com.vodofone.spring.javaconfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomerConfig {

//    <bean id="customerService" class="com.vodofone.spring.javaconfig.CustomerService"/>
    @Bean
    public CustomerService customerService(){
        return new CustomerService();
    }
}
