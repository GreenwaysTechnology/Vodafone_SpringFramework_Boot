package com.telvora.recharge;

import com.telvora.recharge.config.RechargeProperties;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.notification.SmsNotificationSender;
import com.telvora.recharge.payment.PaymentGateway;
import com.telvora.recharge.payment.UpiPaymentGateway;
import com.telvora.recharge.service.RechargeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Starts the whole application context (default profile) and checks wiring and configuration. */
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

    @Test
    void realSmsSenderOutsideDev() {
        assertInstanceOf(SmsNotificationSender.class, context.getBean(NotificationSender.class));
    }

    @Test
    void yamlIsBoundToRechargeProperties() {
        RechargeProperties properties = context.getBean(RechargeProperties.class);

        assertEquals("RCH", properties.transactionPrefix());
        assertEquals("Diwali Dhamaka", properties.offer().name());
        assertEquals(List.of("TV-PP-299", "TV-PP-719"), properties.offer().eligiblePlans());
        assertFalse(properties.offer().enabled());
    }
}
