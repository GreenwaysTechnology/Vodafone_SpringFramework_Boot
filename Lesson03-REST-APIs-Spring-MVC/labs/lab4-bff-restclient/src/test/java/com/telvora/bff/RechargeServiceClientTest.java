package com.telvora.bff;

import com.telvora.bff.client.RechargeServiceClient;
import com.telvora.bff.client.RechargeServiceUnavailableException;
import com.telvora.bff.client.UpstreamProblemException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class RechargeServiceClientTest {

    @Test
    void upstream404BecomesUpstreamProblem() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://recharge-service");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RechargeServiceClient client = new RechargeServiceClient(builder.build());
        server.expect(requestTo("http://recharge-service/api/v1/subscribers/9876500099"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body("""
                        {"type":"https://api.telvora.example/problems/not-found","title":"Resource not found",
                         "status":404,"detail":"Subscriber 9876500099 not found","instance":"/api/v1/subscribers/9876500099"}"""));

        UpstreamProblemException e = assertThrows(UpstreamProblemException.class, () -> client.subscriber("9876500099"));

        assertEquals(404, e.getStatus().value());
        assertEquals("Subscriber 9876500099 not found", e.getProblem().getDetail());
    }

    @Test
    void connectionRefusedBecomesUnavailable() {
        RechargeServiceClient client = new RechargeServiceClient(RestClient.builder().baseUrl("http://localhost:1").build());

        assertThrows(RechargeServiceUnavailableException.class, () -> client.plans());
    }
}
