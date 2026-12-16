package com.telvora.bff.service;

import com.telvora.bff.api.dto.PlanComparison;
import com.telvora.bff.api.dto.PlanComparison.ComparedPlan;
import com.telvora.bff.client.RechargeServiceClient;
import com.telvora.bff.client.dto.PlanDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

/** Fetches each plan from recharge-service (one blocking call per plan) and adds value figures. */
@Service
public class PlanComparisonService {

    private final RechargeServiceClient rechargeService;

    public PlanComparisonService(RechargeServiceClient rechargeService) {
        this.rechargeService = rechargeService;
    }

    public PlanComparison compare(List<String> planCodes) {
        List<ComparedPlan> plans = planCodes.stream()
                .map(rechargeService::plan)            // an unknown code -> upstream 404, passed on to the app
                .map(PlanComparisonService::toCompared)
                .toList();
        String best = plans.stream().min(Comparator.comparing(ComparedPlan::pricePerGb)).orElseThrow().planCode();
        return new PlanComparison(plans, best);
    }

    private static ComparedPlan toCompared(PlanDto p) {
        double totalData = p.dataPerDayGb() * p.validityDays();
        BigDecimal perGb = p.price().divide(BigDecimal.valueOf(totalData), 2, RoundingMode.HALF_UP);
        return new ComparedPlan(p.planCode(), p.name(), p.price(), p.validityDays(), p.pricePerDay(), totalData, perGb);
    }
}
