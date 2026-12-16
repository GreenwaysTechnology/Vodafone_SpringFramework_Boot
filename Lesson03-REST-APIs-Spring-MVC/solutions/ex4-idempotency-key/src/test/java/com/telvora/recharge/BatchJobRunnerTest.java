package com.telvora.recharge;

import com.telvora.recharge.runner.BatchJobRunner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Boots the application in batch mode with command-line arguments, like the scheduler would. */
@SpringBootTest(args = {"--job=bulk-recharge", "--file=samples/bulk-recharges.csv"})
@ActiveProfiles("batch")
class BatchJobRunnerTest {

    @Autowired
    private BatchJobRunner runner;

    @Test
    void bulkFileWithRejectedRowsEndsWithExitCodeOne() {
        assertEquals(1, runner.getExitCode());   // 2 succeeded, 3 failed
    }
}
