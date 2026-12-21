package com.vodafone.employee.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;

/**
 * Sends events to Kafka after the database commit, so nobody hears about an employee who was rolled back.
 * Limitation: if Kafka is down at that moment, the employee is saved but the event is lost (solved in step 8).
 */
@Component
public class EmployeeEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EmployeeEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public EmployeeEventPublisher(KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(EmployeeCreated event) {
        try {
            // The key keeps all events of one employee in one partition, and so in order.
            kafka.send("employee-created", event.employeeId().toString(), json.writeValueAsString(event))
                    .whenComplete((result, failure) -> {
                        if (failure != null) {
                            log.error("Event lost: {}", event, failure);
                        } else {
                            log.info("Sent {}", event);
                        }
                    });
        } catch (RuntimeException e) {
            log.error("Event lost: {}", event, e);
        }
    }
}
