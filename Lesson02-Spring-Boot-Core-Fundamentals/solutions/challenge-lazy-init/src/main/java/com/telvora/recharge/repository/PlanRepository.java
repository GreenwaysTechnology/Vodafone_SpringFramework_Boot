package com.telvora.recharge.repository;

import com.telvora.recharge.model.RechargePlan;

import java.util.List;
import java.util.Optional;

/** Read access to the product catalogue of recharge plans. */
public interface PlanRepository {

    Optional<RechargePlan> findByCode(String planCode);

    List<RechargePlan> findAll();
}
