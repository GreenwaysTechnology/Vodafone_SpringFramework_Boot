package com.telvora.recharge;

import com.telvora.recharge.config.RechargeProperties;
import com.telvora.recharge.notification.NotificationSender;
import com.telvora.recharge.notification.SandboxNotificationSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Same application, "dev" profile: different beans and different values. */
@SpringBootTest
@ActiveProfiles("dev")
class DevProfileTest {

    @Autowired
    private NotificationSender notificationSender;

    @Autowired
    private RechargeProperties properties;

    @Test
    void devUsesTheSandboxSender() {
        assertInstanceOf(SandboxNotificationSender.class, notificationSender);
    }

    @Test
    void devSwitchesTheOfferOn() {
        assertTrue(properties.offer().enabled());   // application-dev.yml overrides application.yml
    }
}
