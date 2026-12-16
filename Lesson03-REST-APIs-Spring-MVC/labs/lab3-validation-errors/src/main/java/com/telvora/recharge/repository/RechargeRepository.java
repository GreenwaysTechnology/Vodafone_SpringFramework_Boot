package com.telvora.recharge.repository;

import com.telvora.recharge.model.RechargeTransaction;

import java.util.List;
import java.util.Optional;

/** Recharge history. Today in memory; a database in a later lesson. */
public interface RechargeRepository {

    /** Reserves the next transaction number (5001, 5002, ...). Safe to call from many threads. */
    long nextId();

    void save(RechargeTransaction transaction);

    Optional<RechargeTransaction> findById(long id);

    /** Newest first. */
    List<RechargeTransaction> findByMsisdn(String msisdn);

    /** Newest first. */
    List<RechargeTransaction> findAll();
}
