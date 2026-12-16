package com.telvora.recharge;

import com.telvora.recharge.runner.BatchJobRunner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(args = "--job=plan-report")
@ActiveProfiles("batch")
class PlanReportJobTest {

    @Autowired
    private BatchJobRunner runner;

    @Test
    void planReportSucceeds() {
        assertEquals(0, runner.getExitCode());
    }
}
