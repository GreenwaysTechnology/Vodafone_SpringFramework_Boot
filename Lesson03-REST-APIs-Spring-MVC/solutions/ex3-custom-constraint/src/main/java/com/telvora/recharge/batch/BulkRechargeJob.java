package com.telvora.recharge.batch;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.Channel;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Bulk recharge for retail distributors: a CSV file with one "msisdn,planCode" per line.
 * Every row goes through the normal RechargeService, so every business rule still applies.
 */
@Component
public class BulkRechargeJob {

    /** Outcome of one file. */
    public record Result(int rows, int succeeded, int failed) {
    }

    private final RechargeService rechargeService;

    public BulkRechargeJob(RechargeService rechargeService) {
        this.rechargeService = rechargeService;
    }

    public Result process(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        int succeeded = 0;
        int failed = 0;
        for (String line : lines.subList(1, lines.size())) {   // line 1 is the header
            if (line.isBlank()) {
                continue;
            }
            String[] columns = line.split(",");
            String msisdn = columns[0].trim();
            String planCode = columns[1].trim();
            try {
                RechargeReceipt receipt = rechargeService.recharge(msisdn, planCode, Channel.RETAIL, null).receipt();
                System.out.println("OK    " + msisdn + " " + planCode + " -> " + receipt.transactionId());
                succeeded++;
            } catch (RechargeException e) {
                System.out.println("FAIL  " + msisdn + " " + planCode + " -> " + e.getMessage());
                failed++;
            }
        }
        return new Result(succeeded + failed, succeeded, failed);
    }
}
