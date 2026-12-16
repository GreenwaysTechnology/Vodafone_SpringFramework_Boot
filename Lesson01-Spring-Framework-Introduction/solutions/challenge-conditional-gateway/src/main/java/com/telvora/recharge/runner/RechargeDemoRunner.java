package com.telvora.recharge.runner;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Runs the same recharge scenario as Labs 1-4, once the application has started. */
@Component
public class RechargeDemoRunner implements CommandLineRunner {

    private final RechargeService rechargeService;

    public RechargeDemoRunner(RechargeService rechargeService) {   // constructor injection, no @Autowired needed
        this.rechargeService = rechargeService;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== Telvora Recharge | Challenge | conditional payment gateway ===");

        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
        System.out.println(receipt.summary());

        try {
            rechargeService.recharge("9876500004", "TV-PP-199");
        } catch (RechargeException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
