package com.telvora.recharge.api;

import com.telvora.recharge.api.dto.RechargeRequest;
import com.telvora.recharge.api.dto.RechargeResponse;
import com.telvora.recharge.exception.RechargeException;
import com.telvora.recharge.model.Channel;
import com.telvora.recharge.model.RechargeTransaction;
import com.telvora.recharge.repository.RechargeRepository;
import com.telvora.recharge.service.RechargeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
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

/**
 * The recharge API: the Lesson 01 use case, now over HTTP.
 *   POST /api/v1/recharges              recharge         201 + Location / 422
 *   GET  /api/v1/recharges/{id}         one recharge     200 / 404
 *   GET  /api/v1/recharges?msisdn=...   history          200
 * Recharges are financial records: there is no PUT and no DELETE.
 */
@RestController
@RequestMapping("/api/v1/recharges")
public class RechargeController {

    private final RechargeService rechargeService;
    private final RechargeRepository rechargeRepository;

    public RechargeController(RechargeService rechargeService, RechargeRepository rechargeRepository) {
        this.rechargeService = rechargeService;
        this.rechargeRepository = rechargeRepository;
    }

    @PostMapping
    public ResponseEntity<RechargeResponse> recharge(@RequestBody RechargeRequest request,
                                                     @RequestHeader(name = "X-Channel", defaultValue = "APP") Channel channel) {
        RechargeTransaction transaction = rechargeService.recharge(
                request.msisdn(), request.planCode(), channel, request.invoiceEmail());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(transaction.id()).toUri();
        return ResponseEntity.created(location).body(RechargeResponse.from(transaction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RechargeResponse> getRecharge(@PathVariable long id) {
        return ResponseEntity.of(rechargeRepository.findById(id).map(RechargeResponse::from));
    }

    @GetMapping
    public List<RechargeResponse> listRecharges(@RequestParam(required = false) String msisdn) {
        List<RechargeTransaction> found = msisdn == null
                ? rechargeRepository.findAll()
                : rechargeRepository.findByMsisdn(msisdn);
        return found.stream().map(RechargeResponse::from).toList();
    }

    /**
     * A LOCAL exception handler: it only catches exceptions thrown by THIS controller.
     * Returning a ProblemDetail makes Spring answer with application/problem+json (RFC 9457).
     * Lab 3 moves error handling into one @RestControllerAdvice for every controller.
     */
    @ExceptionHandler(RechargeException.class)
    public ProblemDetail rechargeRejected(RechargeException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
        problem.setTitle("Recharge rejected");
        return problem;
    }
}
