package com.vadafone.spring.di;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * The dependent: NotificationService needs an EmailService.
 * It does NOT create it with "new"; Spring injects it using @Autowired.
 */
@Service
public class NotificationService {

    // Field injection: Spring finds the EmailService bean and assigns it here
    @Autowired
    private EmailService emailService;

    public NotificationService() {
        System.out.println("NotificationService created");
    }

    public String notifyCustomer(String customer, String message) {
        return emailService.sendEmail(customer, message);
    }
}
