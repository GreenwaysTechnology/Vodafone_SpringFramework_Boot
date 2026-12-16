package com.telvora.recharge;

import com.telvora.recharge.payment.UpiPaymentGateway;
import com.telvora.recharge.service.RechargeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Starts the whole application context once and checks that the wiring is correct. */
@SpringBootTest
class RechargeServiceApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertNotNull(context.getBean(RechargeService.class));
    }

    @Test
    void upiIsThePrimaryPaymentGateway() {
        assertInstanceOf(UpiPaymentGateway.class,
                context.getBean(com.telvora.recharge.payment.PaymentGateway.class));
    }
}
