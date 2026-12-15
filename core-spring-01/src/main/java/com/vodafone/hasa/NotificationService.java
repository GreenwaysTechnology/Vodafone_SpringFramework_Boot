package com.vodafone.hasa;

public class NotificationService {
    //hold email service or/and SMS Service
    //has-a relation
//    private EmailService emailService =new EmailService();
//    private SMSService smsService =new SMSService();

    private EmailService emailService;
    private SMSService smsService;

//    NotificationService() {
//        this.smsService = new SMSService();
//        this.emailService = new EmailService();
//    }
    NotificationService(){

    }
    //Dependency injection : CREATE OBJECT OUTSIDE OF THIS class and inject here
    NotificationService(EmailService emailService,SMSService smsService){
        this.emailService = emailService;
        this.smsService = smsService;
    }

    void sendNotfication(String message) {
        emailService.sendEmail(message);
        smsService.sendSMS(message);
    }
}
