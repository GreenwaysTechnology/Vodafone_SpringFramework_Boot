package com.telvora.recharge.api;

import com.telvora.recharge.api.dto.SubscriberResponse;
import com.telvora.recharge.repository.SubscriberRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only view of subscribers, used by the MyTelvora app (through the BFF, Lab 4). */
@RestController
@RequestMapping("/api/v1/subscribers")
public class SubscriberController {

    private final SubscriberRepository subscriberRepository;

    public SubscriberController(SubscriberRepository subscriberRepository) {
        this.subscriberRepository = subscriberRepository;
    }

    @GetMapping("/{msisdn}")
    public ResponseEntity<SubscriberResponse> getSubscriber(@PathVariable String msisdn) {
        // ResponseEntity.of(optional): 200 with the body if present, 404 if empty
        return ResponseEntity.of(subscriberRepository.findByMsisdn(msisdn).map(SubscriberResponse::from));
    }
}
