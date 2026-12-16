package com.vadafone.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// Created only when the "dev" profile is active
@Component
@Profile("dev")
public class DevDatabaseService implements DatabaseService {

    @Value("${app.db.url}")
    private String dbUrl;

    @Override
    public String describe() {
        return "DevDatabaseService -> " + dbUrl;
    }
}
