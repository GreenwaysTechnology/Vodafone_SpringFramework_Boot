package com.vodofone.spring;

public class NotificationService {

    //    Dependency of this class
    EmailService emailService;

    public NotificationService() {
    }

    NotificationService(EmailService emailService) {
        this.emailService = emailService;
    }

    public void sendNotification(String message) {
        this.emailService.sendEmail(message);
    }
}
