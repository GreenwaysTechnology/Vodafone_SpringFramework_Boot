package com.vodofone.spring.javaconfig;

//App config is equal to beans.xml

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

// Root configuration: pulls in the bean definitions from the separate config classes.
// XML equivalent:
//    <import resource="hello-config.xml"/>
//    <import resource="customer-config.xml"/>
//    <import resource="order-config.xml"/>
@Configuration
@Import({HelloConfig.class, CustomerConfig.class, OrderConfig.class})
public class AppConfig {
}
