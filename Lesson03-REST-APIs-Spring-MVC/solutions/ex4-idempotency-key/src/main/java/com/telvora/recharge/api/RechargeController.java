package com.telvora.recharge.api;

import com.telvora.recharge.api.dto.RechargeRequest;
import com.telvora.recharge.api.dto.RechargeResponse;
import com.telvora.recharge.exception.ResourceNotFoundException;
import com.telvora.recharge.model.Channel;
import com.telvora.recharge.model.RechargeTransaction;
import com.telvora.recharge.repository.RechargeRepository;
import com.telvora.recharge.service.RechargeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * The recharge API: the Lesson 01 use case, now over HTTP.
 *   POST /api/v1/recharges              recharge         201 + Location / 400 / 404 / 422
 *   GET  /api/v1/recharges/{id}         one recharge     200 / 404
 *   GET  /api/v1/recharges?msisdn=...   history          200
 * Recharges are financial records: there is no PUT and no DELETE.
 *
 * Exercise 4: an optional Idempotency-Key header. Repeating a request with the same key returns
 * the first result with 200 OK and Idempotent-Replayed: true, and charges nothing.
 */
@RestController
@RequestMapping("/api/v1/recharges")
public class RechargeController {

    private final RechargeService rechargeService;
    private final RechargeRepository rechargeRepository;
    private final IdempotencyStore idempotencyStore;

    public RechargeController(RechargeService rechargeService, RechargeRepository rechargeRepository,
                              IdempotencyStore idempotencyStore) {
        this.rechargeService = rechargeService;
        this.rechargeRepository = rechargeRepository;
        this.idempotencyStore = idempotencyStore;
    }

    @PostMapping
    public ResponseEntity<RechargeResponse> recharge(@Valid @RequestBody RechargeRequest request,
                                                     @RequestHeader(name = "X-Channel", defaultValue = "APP") Channel channel,
                                                     @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        if (idempotencyKey != null) {
            Optional<Long> earlier = idempotencyStore.claim(idempotencyKey, request.msisdn() + "|" + request.planCode());
            if (earlier.isPresent()) {
                RechargeTransaction first = rechargeRepository.findById(earlier.get()).orElseThrow();
                return ResponseEntity.ok()                                     // 200, not 201: nothing new was created
                        .header("Idempotent-Replayed", "true")
                        .body(RechargeResponse.from(first));
            }
        }
        RechargeTransaction transaction;
        try {
            transaction = rechargeService.recharge(request.msisdn(), request.planCode(), channel, request.invoiceEmail());
        } catch (RuntimeException e) {
            if (idempotencyKey != null) {
                idempotencyStore.release(idempotencyKey);
            }
            throw e;
        }
        if (idempotencyKey != null) {
            idempotencyStore.complete(idempotencyKey, transaction.id());
        }
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(transaction.id()).toUri();
        return ResponseEntity.created(location).body(RechargeResponse.from(transaction));
    }

    @GetMapping("/{id}")
    public RechargeResponse getRecharge(@PathVariable long id) {
        return rechargeRepository.findById(id).map(RechargeResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Recharge " + id + " not found"));
    }

    @GetMapping
    public List<RechargeResponse> listRecharges(@RequestParam(required = false) String msisdn) {
        List<RechargeTransaction> found = msisdn == null
                ? rechargeRepository.findAll()
                : rechargeRepository.findByMsisdn(msisdn);
        return found.stream().map(RechargeResponse::from).toList();
    }
}
