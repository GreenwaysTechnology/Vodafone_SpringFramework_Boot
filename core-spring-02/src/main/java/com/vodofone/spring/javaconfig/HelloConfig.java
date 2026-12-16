package com.vodofone.spring.javaconfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HelloConfig {

//    <bean id="helloService" class="com.vodofone.spring.javaconfig.HelloService"/>
    @Bean
    public HelloService helloService(){
        return new HelloService();
    }
}
