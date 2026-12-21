package com.vodafone.employee.event;

import com.vodafone.employee.service.DepartmentDeletionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DepartmentDeletionListener {

    private final DepartmentDeletionService service;
    private final JsonMapper json;

    public DepartmentDeletionListener(DepartmentDeletionService service, JsonMapper json) {
        this.service = service;
        this.json = json;
    }

    @KafkaListener(topics = "department-deletion-requested")
    public void on(String message) {
        service.decide(json.readValue(message, DepartmentDeletionRequested.class));
    }
}
