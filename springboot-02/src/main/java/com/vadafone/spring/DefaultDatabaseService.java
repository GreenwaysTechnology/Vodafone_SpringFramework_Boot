package com.vadafone.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// Created when neither "dev" nor "prod" is active
@Component
@Profile("!dev & !prod")
public class DefaultDatabaseService implements DatabaseService {

    @Value("${app.db.url}")
    private String dbUrl;

    @Override
    public String describe() {
        return "DefaultDatabaseService -> " + dbUrl;
    }
}
