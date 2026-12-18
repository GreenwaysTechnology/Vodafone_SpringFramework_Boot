package com.vodafone.department.controller;

import com.vodafone.department.config.EmsProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Shows the settings this service is using right now. */
@RestController
public class InfoController {

    public record InfoResponse(String service, String companyName, String supportEmail) {
    }

    private final String serviceName;
    private final EmsProperties properties;

    public InfoController(@Value("${spring.application.name}") String serviceName, EmsProperties properties) {
        this.serviceName = serviceName;
        this.properties = properties;
    }

    @GetMapping("/api/info")
    public InfoResponse info() {
        return new InfoResponse(serviceName, properties.getCompanyName(), properties.getSupportEmail());
    }
}
