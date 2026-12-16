package com.telvora.recharge;

import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.UpiPaymentGateway;
import com.telvora.recharge.service.RechargeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Starts the whole application context once and checks the wiring. */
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
        assertInstanceOf(UpiPaymentGateway.class, context.getBean(PaymentGateway.class));
    }

    @Test
    void clockBeanUsesIndiaTime() {
        assertEquals("Asia/Kolkata", context.getBean(Clock.class).getZone().getId());
    }
}
