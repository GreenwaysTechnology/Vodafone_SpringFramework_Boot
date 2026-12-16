package com.telvora.recharge;

import com.telvora.recharge.runner.BatchJobRunner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(args = "--job=tariff-sync")
@ActiveProfiles("batch")
class UnknownJobTest {

    @Autowired
    private BatchJobRunner runner;

    @Test
    void unknownJobEndsWithExitCodeTwo() {
        assertEquals(2, runner.getExitCode());
    }
}
