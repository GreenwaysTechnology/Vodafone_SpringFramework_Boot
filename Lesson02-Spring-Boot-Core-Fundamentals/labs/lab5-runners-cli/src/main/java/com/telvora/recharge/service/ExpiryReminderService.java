package com.telvora.recharge.service;

import com.telvora.recharge.model.ConnectionType;
import com.telvora.recharge.model.Subscriber;
import com.telvora.recharge.model.SubscriberStatus;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.repository.SubscriberRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Reminds prepaid customers whose plan is about to expire.
 * Telvora's DLT-registered SMS templates cover transactional messages only,
 * so reminders go out by e-mail: we ask for that bean explicitly with @Qualifier.
 */
@Service
public class ExpiryReminderService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);

    private final SubscriberRepository subscriberRepository;
    private final NotificationSender emailSender;
    private final Clock clock;

    public ExpiryReminderService(SubscriberRepository subscriberRepository,
                                 @Qualifier("emailNotificationSender") NotificationSender emailSender,
                                 Clock clock) {
        this.subscriberRepository = subscriberRepository;
        this.emailSender = emailSender;
        this.clock = clock;
        System.out.println("[init] ExpiryReminderService created with "
                + emailSender.getClass().getSimpleName());
    }

    /** Sends a reminder to every active prepaid subscriber whose plan ends within the given days. */
    public int sendReminders(int withinDays) {
        LocalDate today = LocalDate.now(clock);
        LocalDate lastDay = today.plusDays(withinDays);
        int sent = 0;
        for (Subscriber subscriber : subscriberRepository.findAll()) {
            boolean eligible = subscriber.getConnectionType() == ConnectionType.PREPAID
                    && subscriber.getStatus() == SubscriberStatus.ACTIVE
                    && subscriber.getValidTill() != null
                    && !subscriber.getValidTill().isBefore(today)
                    && !subscriber.getValidTill().isAfter(lastDay);
            if (eligible) {
                long daysLeft = ChronoUnit.DAYS.between(today, subscriber.getValidTill());
                emailSender.send(subscriber.getMsisdn(), "Dear " + subscriber.getName() + ", your plan "
                        + subscriber.getCurrentPlanCode() + " expires on " + subscriber.getValidTill().format(DATE)
                        + " (" + daysLeft + " days left). Recharge on the MyTelvora app or dial *123#.");
                sent++;
            }
        }
        return sent;
    }
}
