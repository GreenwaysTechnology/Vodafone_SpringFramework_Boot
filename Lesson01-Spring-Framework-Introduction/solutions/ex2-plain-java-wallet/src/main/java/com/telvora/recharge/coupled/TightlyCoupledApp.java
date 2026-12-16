package com.telvora.recharge.coupled;

import com.telvora.recharge.model.RechargeReceipt;

/** Lab 1 - Part A: run the tightly coupled version. */
public class TightlyCoupledApp {

    public static void main(String[] args) {
        System.out.println("=== Telvora Recharge | Exercise 2 | tightly coupled with Telvora Wallet ===");

        TightlyCoupledRechargeService rechargeService = new TightlyCoupledRechargeService();

        RechargeReceipt receipt = rechargeService.recharge("9876500001", "TV-PP-299");
        System.out.println(receipt.summary());
    }
}
