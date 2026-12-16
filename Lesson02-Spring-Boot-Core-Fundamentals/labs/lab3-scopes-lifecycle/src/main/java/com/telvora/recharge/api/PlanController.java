package com.telvora.recharge.api;

import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.repository.PlanRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * A first taste of the web layer: the plan catalogue as JSON.
 * Embedded Tomcat, DispatcherServlet and JSON conversion are all auto-configured.
 * (REST APIs are covered in depth in a later lesson.)
 */
@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    private final PlanRepository planRepository;

    public PlanController(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping
    public List<RechargePlan> listPlans() {
        return planRepository.findAll();
    }
}
