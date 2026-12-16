package com.vadafone.spring.value;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Reads database settings from application.properties using @Value.
 * Syntax: @Value("${property.key}") or @Value("${property.key:defaultValue}")
 */
@Component
public class UserDb {

    @Value("${db.url}")
    private String url;

    @Value("${db.username}")
    private String username;

    @Value("${db.password}")
    private String password;

    @Value("${db.driver}")
    private String driver;

    // Spring converts the String value to int automatically
    @Value("${db.pool-size}")
    private int poolSize;

    // Property is not defined in application.properties, so the default (30) is used
    @Value("${db.timeout:30}")
    private int timeout;

    public void printDetails() {
        System.out.println("----- UserDb properties -----");
        System.out.println("URL       : " + url);
        System.out.println("Username  : " + username);
        System.out.println("Password  : " + password);
        System.out.println("Driver    : " + driver);
        System.out.println("Pool size : " + poolSize);
        System.out.println("Timeout   : " + timeout + " (default value)");
    }
}
