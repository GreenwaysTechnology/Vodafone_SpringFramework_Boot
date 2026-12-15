package com.vodafone.hasa;

public class HASAApp {
    public static void main(String[] args) {

//        NotificationService notificationService = new NotificationService();
//        notificationService.sendNotfication("Money has been transfered!");

//        SMSService smsService  =new SMSService();
//        EmailService emailService = new EmailService();
//        //create objects and pass its references
//        NotificationService notificationService = new NotificationService(emailService,smsService);
//        notificationService.sendNotfication("Money has been transfered!");
        //create objects and pass its references
        NotificationService notificationService = new
                NotificationService(new EmailService(), new SMSService());
        notificationService.sendNotfication("Money has been transfered!");

    }
}
