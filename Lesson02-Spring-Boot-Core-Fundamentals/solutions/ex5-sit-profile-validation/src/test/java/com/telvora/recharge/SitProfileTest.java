package com.telvora.recharge;

import com.telvora.recharge.config.RechargeProperties;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.notification.SmsNotificationSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("sit")
class SitProfileTest {

    @Autowired
    private NotificationSender notificationSender;

    @Autowired
    private RechargeProperties properties;

    @Value("${server.port}")
    private int port;

    @Test
    void sitSendsRealSmsWithTheTestHeader() {
        SmsNotificationSender sms = assertInstanceOf(SmsNotificationSender.class, notificationSender);
        assertEquals("TVTEST", sms.getSenderId());
    }

    @Test
    void sitOverridesPrefixOfferAndPort() {
        assertEquals("SIT", properties.transactionPrefix());
        assertTrue(properties.offer().enabled());
        assertEquals(18084, port);
    }
}
