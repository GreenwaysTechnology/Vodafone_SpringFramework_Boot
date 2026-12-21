package com.vodafone.notification.event;

import com.vodafone.notification.entity.Notification;
import com.vodafone.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EmployeeEventListener {

    private static final Logger log = LoggerFactory.getLogger(EmployeeEventListener.class);

    private final NotificationRepository repository;
    private final JsonMapper json;

    public EmployeeEventListener(NotificationRepository repository, JsonMapper json) {
        this.repository = repository;
        this.json = json;
    }

    /** Training: the welcome mail is stored in a table instead of being sent. */
    @KafkaListener(topics = "employee-created")
    public void on(String message) {
        EmployeeCreated event = json.readValue(message, EmployeeCreated.class);
        if (repository.existsByEventId(event.eventId())) {
            log.info("Event {} was handled before, ignored", event.eventId());
            return;
        }
        repository.save(new Notification(event.eventId(), event.email(),
                "Welcome to the company, " + event.firstName() + "!"));
        log.info("Welcome message for {}", event.email());
    }
}
