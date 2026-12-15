package com.vodofone.spring;

import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class ReferenceTypeInjection {
    public static void main(String[] args) {
        ApplicationContext applicationContext = new ClassPathXmlApplicationContext("beans.xml");
        NotificationService notificationService=applicationContext.getBean(NotificationService.class);
        notificationService.sendNotification("The mail has been sent!!");
    }
}
