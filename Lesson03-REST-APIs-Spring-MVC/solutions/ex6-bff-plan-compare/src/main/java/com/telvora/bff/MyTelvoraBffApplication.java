package com.telvora.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * mytelvora-bff: the Backend-for-Frontend of the MyTelvora app.
 * The app makes ONE call per screen; the BFF calls the backend services, combines their answers
 * and returns exactly the JSON the screen needs.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class MyTelvoraBffApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyTelvoraBffApplication.class, args);
    }
}
