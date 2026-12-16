package com.telvora.bff.client;

import com.telvora.bff.client.dto.PlanDto;
import com.telvora.bff.client.dto.RechargeCommand;
import com.telvora.bff.client.dto.RechargeDto;
import com.telvora.bff.client.dto.SubscriberDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Supplier;

/**
 * Typed access to recharge-service's REST API. Every method is a BLOCKING call:
 * the calling Tomcat thread waits until the answer arrives (or the read timeout fires).
 */
@Component
public class RechargeServiceClient {

    private static final ParameterizedTypeReference<List<PlanDto>> PLAN_LIST = new ParameterizedTypeReference<>() { };
    private static final ParameterizedTypeReference<List<RechargeDto>> RECHARGE_LIST = new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public RechargeServiceClient(RestClient rechargeServiceRestClient) {
        this.restClient = rechargeServiceRestClient;
    }

    public SubscriberDto subscriber(String msisdn) {
        return call(() -> restClient.get().uri("/api/v1/subscribers/{msisdn}", msisdn)
                .retrieve().body(SubscriberDto.class));
    }

    public PlanDto plan(String planCode) {
        return call(() -> restClient.get().uri("/api/v1/plans/{planCode}", planCode)
                .retrieve().body(PlanDto.class));
    }

    public List<PlanDto> plans() {
        return call(() -> restClient.get().uri("/api/v1/plans").retrieve().body(PLAN_LIST));
    }

    public List<RechargeDto> recharges(String msisdn) {
        return call(() -> restClient.get().uri(uri -> uri.path("/api/v1/recharges").queryParam("msisdn", msisdn).build())
                .retrieve().body(RECHARGE_LIST));
    }

    public RechargeDto recharge(RechargeCommand command) {
        return call(() -> restClient.post().uri("/api/v1/recharges")
                .contentType(MediaType.APPLICATION_JSON)
                .body(command)
                .retrieve().body(RechargeDto.class));
    }

    /** Translates RestClient's exceptions into the BFF's own: a 4xx problem, or "unavailable". */
    private static <T> T call(Supplier<T> request) {
        try {
            return request.get();
        } catch (HttpClientErrorException e) {                 // 4xx from recharge-service
            throw new UpstreamProblemException(e.getStatusCode(), e.getResponseBodyAs(ProblemDetail.class));
        } catch (ResourceAccessException e) {                  // connection refused, timeout
            throw new RechargeServiceUnavailableException(e);
        }
    }
}
