package com.telvora.recharge.runner;

import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.RechargeReceipt;
import com.telvora.recharge.service.RechargeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Runs the standard Telvora recharge scenario once the application has started. */
@Component
@Order(2)
public class RechargeDemoRunner implements CommandLineRunner {

    private final RechargeService rechargeService;

    public RechargeDemoRunner(RechargeService rechargeService) {
        this.rechargeService = rechargeService;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== Telvora Recharge | Lesson 02 | Lab 1 ===");

        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
        System.out.println(receipt.summary());

        try {
            rechargeService.recharge("9876500004", "TV-PP-199");
        } catch (RechargeException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
