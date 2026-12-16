package com.telvora.bff;

import com.telvora.bff.config.RechargeServiceProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** The context starts without recharge-service running: nothing is called at startup. */
@SpringBootTest
class MyTelvoraBffApplicationTests {

    @Autowired
    private RestClient rechargeServiceRestClient;

    @Autowired
    private RechargeServiceProperties properties;

    @Test
    void restClientIsConfigured() {
        assertNotNull(rechargeServiceRestClient);
        assertEquals("http://localhost:8084", properties.baseUrl().toString());
    }
}
