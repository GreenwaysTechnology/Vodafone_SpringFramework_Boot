package com.telvora.recharge.api;

import com.telvora.recharge.api.dto.PlanRequest;
import com.telvora.recharge.api.dto.PlanResponse;
import com.telvora.recharge.api.dto.PlanUpdateRequest;
import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.service.PlanCatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

/**
 * The plan catalogue API.
 *   GET    /api/v1/plans                  list (optional filters)      200
 *   GET    /api/v1/plans/{planCode}       one plan                     200 / 404
 *   POST   /api/v1/plans                  create                       201 + Location / 409
 *   PUT    /api/v1/plans/{planCode}       replace name, price, ...     200 / 404
 *   DELETE /api/v1/plans/{planCode}       remove                       204 / 404
 * Changes need the X-Telvora-User header (set by the API gateway) for the audit log.
 */
@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    private final PlanCatalogService catalog;

    public PlanController(PlanCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<PlanResponse> listPlans(@RequestParam(required = false) BigDecimal maxPrice,
                                        @RequestParam(defaultValue = "0") double minDataPerDayGb) {
        return catalog.search(maxPrice, minDataPerDayGb).stream().map(PlanResponse::from).toList();
    }

    @GetMapping("/{planCode}")
    public ResponseEntity<PlanResponse> getPlan(@PathVariable String planCode) {
        return catalog.find(planCode)
                .map(plan -> ResponseEntity.ok(PlanResponse.from(plan)))      // 200 + body
                .orElse(ResponseEntity.notFound().build());                   // 404, empty body
    }

    @PostMapping
    public ResponseEntity<PlanResponse> createPlan(@RequestBody PlanRequest request,
                                                   @RequestHeader("X-Telvora-User") String user) {
        RechargePlan plan = request.toPlan();
        if (!catalog.create(plan)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();        // 409: code already in use
        }
        System.out.println("[catalogue] " + user + " created " + plan.planCode());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{planCode}").buildAndExpand(plan.planCode()).toUri();
        return ResponseEntity.created(location).body(PlanResponse.from(plan)); // 201 + Location header
    }

    @PutMapping("/{planCode}")
    public ResponseEntity<PlanResponse> updatePlan(@PathVariable String planCode,
                                                   @RequestBody PlanUpdateRequest request,
                                                   @RequestHeader("X-Telvora-User") String user) {
        return catalog.update(request.toPlan(planCode))
                .map(plan -> {
                    System.out.println("[catalogue] " + user + " updated " + planCode);
                    return ResponseEntity.ok(PlanResponse.from(plan));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{planCode}")
    public ResponseEntity<Void> deletePlan(@PathVariable String planCode,
                                           @RequestHeader("X-Telvora-User") String user) {
        if (!catalog.delete(planCode)) {
            return ResponseEntity.notFound().build();
        }
        System.out.println("[catalogue] " + user + " deleted " + planCode);
        return ResponseEntity.noContent().build();                            // 204, no body
    }
}
