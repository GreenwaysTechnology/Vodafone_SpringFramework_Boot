package com.vadafone.spring.di;

import org.springframework.stereotype.Service;

/**
 * The dependency: a simple service that "sends" an email.
 * Spring creates one instance (singleton bean) and manages it.
 */
@Service
public class EmailService {

    public EmailService() {
        System.out.println("EmailService created by Spring");
    }

    public String sendEmail(String to, String message) {
        return "Email sent to " + to + " : " + message;
    }
}
