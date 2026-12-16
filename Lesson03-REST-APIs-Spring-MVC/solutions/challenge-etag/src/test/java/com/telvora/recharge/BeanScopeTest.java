package com.telvora.recharge;

import com.telvora.recharge.audit.RechargeAuditTrail;
import com.telvora.recharge.service.RechargeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Proves the two scopes against the real container. */
@SpringBootTest
class BeanScopeTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void rechargeServiceIsASingleton() {
        assertSame(context.getBean(RechargeService.class), context.getBean(RechargeService.class));
    }

    @Test
    void auditTrailIsAPrototype() {
        assertNotSame(context.getBean(RechargeAuditTrail.class), context.getBean(RechargeAuditTrail.class));
    }
}
