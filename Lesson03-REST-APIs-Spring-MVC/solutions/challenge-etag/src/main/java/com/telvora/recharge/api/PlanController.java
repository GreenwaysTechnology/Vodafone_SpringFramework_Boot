package com.telvora.recharge.api;

import com.telvora.recharge.api.dto.PlanRequest;
import com.telvora.recharge.api.dto.PlanResponse;
import com.telvora.recharge.api.dto.PlanUpdateRequest;
import com.telvora.recharge.exception.PlanAlreadyExistsException;
import com.telvora.recharge.exception.PreconditionException;
import com.telvora.recharge.exception.ResourceNotFoundException;
import com.telvora.recharge.model.RechargePlan;
import com.telvora.recharge.service.PlanCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.DigestUtils;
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
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * The plan catalogue API (Lab 3 version).
 * Only the happy path is left in the controller: invalid input (@Valid), unknown plans and
 * duplicate codes are turned into RFC 9457 problem details by ApiExceptionHandler.
 *
 * Challenge: ETags. GET returns an ETag; Spring answers 304 Not Modified by itself when the client sends
 * a matching If-None-Match. PUT requires If-Match (428 without it, 412 when the plan changed meanwhile),
 * so two admins can never overwrite each other's change without noticing (optimistic concurrency).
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
        RechargePlan plan = catalog.find(planCode).orElseThrow(() -> notFound(planCode));
        // With an ETag on a GET response, Spring compares it with If-None-Match and sends 304 if equal
        return ResponseEntity.ok().eTag(etag(plan)).body(PlanResponse.from(plan));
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
    public ResponseEntity<PlanResponse> updatePlan(@PathVariable String planCode,
                                                   @Valid @RequestBody PlanUpdateRequest request,
                                                   @RequestHeader("X-Telvora-User") String user,
                                                   @RequestHeader(name = "If-Match", required = false) String ifMatch) {
        RechargePlan current = catalog.find(planCode).orElseThrow(() -> notFound(planCode));
        if (ifMatch == null) {
            throw new PreconditionException(HttpStatus.PRECONDITION_REQUIRED,
                    "Send If-Match with the ETag of the plan you are changing");
        }
        if (!ifMatch.equals(etag(current))) {
            throw new PreconditionException(HttpStatus.PRECONDITION_FAILED,
                    "Plan " + planCode + " was changed by someone else: GET it again and repeat your change");
        }
        RechargePlan plan = catalog.update(request.toPlan(planCode)).orElseThrow(() -> notFound(planCode));
        System.out.println("[catalogue] " + user + " updated " + planCode);
        return ResponseEntity.ok().eTag(etag(plan)).body(PlanResponse.from(plan));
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

    /** A strong ETag: a hash of everything that defines the plan, in quotes as HTTP requires. */
    static String etag(RechargePlan plan) {
        return "\"" + DigestUtils.md5DigestAsHex(plan.toString().getBytes(StandardCharsets.UTF_8)).substring(0, 16) + "\"";
    }

    private static ResourceNotFoundException notFound(String planCode) {
        return new ResourceNotFoundException("Plan " + planCode + " not found");
    }
}
