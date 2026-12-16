package com.telvora.recharge.api;

import com.telvora.recharge.api.dto.PlanRequest;
import com.telvora.recharge.api.dto.PlanResponse;
import com.telvora.recharge.api.dto.PlanUpdateRequest;
import com.telvora.recharge.exception.PlanAlreadyExistsException;
import com.telvora.recharge.exception.ResourceNotFoundException;
import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.service.PlanCatalogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
 * The plan catalogue API (Lab 3 version).
 * Only the happy path is left in the controller: invalid input (@Valid), unknown plans and
 * duplicate codes are turned into RFC 9457 problem details by ApiExceptionHandler.
 */
@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    private final PlanCatalogService catalog;

    public PlanController(PlanCatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * Exercise 2: one page of the catalogue, cheapest first. The total number of matching plans
     * travels in the X-Total-Count response header, so the body stays a plain JSON array.
     * @Min/@Max on the parameters are checked by Spring's built-in method validation (400 if broken).
     */
    @GetMapping
    public ResponseEntity<List<PlanResponse>> listPlans(@RequestParam(required = false) BigDecimal maxPrice,
                                                        @RequestParam(defaultValue = "0") double minDataPerDayGb,
                                                        @RequestParam(defaultValue = "0") @Min(0) int page,
                                                        @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        List<PlanResponse> matching = catalog.search(maxPrice, minDataPerDayGb).stream().map(PlanResponse::from).toList();
        List<PlanResponse> onePage = matching.stream().skip((long) page * size).limit(size).toList();
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(matching.size()))
                .body(onePage);
    }

    @GetMapping("/{planCode}")
    public PlanResponse getPlan(@PathVariable String planCode) {
        return catalog.find(planCode).map(PlanResponse::from).orElseThrow(() -> notFound(planCode));
    }

    @PostMapping
    public ResponseEntity<PlanResponse> createPlan(@Valid @RequestBody PlanRequest request,
                                                   @RequestHeader("X-Telvora-User") String user) {
        RechargePlan plan = request.toPlan();
        if (!catalog.create(plan)) {
            throw new PlanAlreadyExistsException(plan.planCode());
        }
        System.out.println("[catalogue] " + user + " created " + plan.planCode());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{planCode}").buildAndExpand(plan.planCode()).toUri();
        return ResponseEntity.created(location).body(PlanResponse.from(plan));
    }

    @PutMapping("/{planCode}")
    public PlanResponse updatePlan(@PathVariable String planCode,
                                   @Valid @RequestBody PlanUpdateRequest request,
                                   @RequestHeader("X-Telvora-User") String user) {
        RechargePlan plan = catalog.update(request.toPlan(planCode)).orElseThrow(() -> notFound(planCode));
        System.out.println("[catalogue] " + user + " updated " + planCode);
        return PlanResponse.from(plan);
    }

    @DeleteMapping("/{planCode}")
    public ResponseEntity<Void> deletePlan(@PathVariable String planCode,
                                           @RequestHeader("X-Telvora-User") String user) {
        if (!catalog.delete(planCode)) {
            throw notFound(planCode);
        }
        System.out.println("[catalogue] " + user + " deleted " + planCode);
        return ResponseEntity.noContent().build();
    }

    private static ResourceNotFoundException notFound(String planCode) {
        return new ResourceNotFoundException("Plan " + planCode + " not found");
    }
}
