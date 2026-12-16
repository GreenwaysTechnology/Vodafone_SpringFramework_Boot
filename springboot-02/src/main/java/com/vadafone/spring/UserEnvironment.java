package com.vadafone.spring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class UserEnvironment {

    // Environment holds every property Spring knows about:
    // application.properties, system properties, OS environment variables, etc.
    @Autowired
    private Environment env;


    public void printUserDetails() {
        System.out.println("---- Properties read using Environment ----");

        // 1. getProperty(key) - returns null if the key is missing
        System.out.println("Name     : " + env.getProperty("users.name","Dummy User"));
        System.out.println("Email    : " + env.getProperty("users.email","dummy@dummy.com"));
        System.out.println("City     : " + env.getProperty("users.city","dummycity"));
        System.out.println("State    : " + env.getProperty("users.state","dummyState"));

        // 2. getProperty(key, default) - returns the default if the key is missing
        System.out.println("Country  : " + env.getProperty("users.country", "India"));

        // 3. getProperty(key, type, default) - converts the value to another type
        Integer port = env.getProperty("server.port", Integer.class, 8080);
        System.out.println("Port     : " + port);

        // 4. containsProperty(key) - check whether a key exists
        System.out.println("Has users.name?    " + env.containsProperty("users.name"));
        System.out.println("Has users.country? " + env.containsProperty("users.country"));

        // 5. Built-in Spring property and OS/system values come from the same Environment
        System.out.println("App Name : " + env.getProperty("spring.application.name"));
        System.out.println("Java     : " + env.getProperty("java.version"));
        System.out.println("OS       : " + env.getProperty("os.name"));

        // 6. Active profiles
        System.out.println("Profiles : " + String.join(", ", env.getDefaultProfiles()) + " (default)");

        // 7. getRequiredProperty(key) - throws IllegalStateException if the key is missing
        System.out.println("Required : " + env.getRequiredProperty("users.name"));
    }
}
