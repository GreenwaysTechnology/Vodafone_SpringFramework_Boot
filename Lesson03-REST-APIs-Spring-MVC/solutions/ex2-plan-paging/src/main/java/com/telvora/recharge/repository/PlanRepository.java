package com.telvora.recharge.repository;

import com.telvora.recharge.model.RechargePlan;

import java.util.List;
import java.util.Optional;

/** Access to the product catalogue of recharge plans. Writable from Lesson 03 (catalogue admin API). */
public interface PlanRepository {

    Optional<RechargePlan> findByCode(String planCode);

    List<RechargePlan> findAll();

    /** Inserts or replaces the plan with the same code. */
    void save(RechargePlan plan);

    /** @return true if a plan was removed */
    boolean deleteByCode(String planCode);
}
