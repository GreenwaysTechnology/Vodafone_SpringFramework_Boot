package com.vodafone.department.event;

import com.vodafone.department.service.DepartmentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DepartmentDeletionListener {

    private final DepartmentService service;
    private final JsonMapper json;

    public DepartmentDeletionListener(DepartmentService service, JsonMapper json) {
        this.service = service;
        this.json = json;
    }

    @KafkaListener(topics = "department-deletion-decided")
    public void on(String message) {
        service.finishDeletion(json.readValue(message, DepartmentDeletionDecided.class));
    }
}
