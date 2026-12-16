package com.telvora.bff.api;

import com.telvora.bff.api.dto.BffRechargeRequest;
import com.telvora.bff.client.RechargeServiceClient;
import com.telvora.bff.client.dto.RechargeCommand;
import com.telvora.bff.client.dto.RechargeDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Proxies the app's "Recharge now" button to recharge-service (X-Channel: APP is added by the RestClient). */
@RestController
@RequestMapping("/bff/v1/recharges")
public class BffRechargeController {

    private final RechargeServiceClient rechargeService;

    public BffRechargeController(RechargeServiceClient rechargeService) {
        this.rechargeService = rechargeService;
    }

    @PostMapping
    public ResponseEntity<RechargeDto> recharge(@Valid @RequestBody BffRechargeRequest request) {
        RechargeDto created = rechargeService.recharge(
                new RechargeCommand(request.msisdn(), request.planCode(), request.invoiceEmail()));
        // 201 without Location: the BFF does not expose the recharge as a resource of its own
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
