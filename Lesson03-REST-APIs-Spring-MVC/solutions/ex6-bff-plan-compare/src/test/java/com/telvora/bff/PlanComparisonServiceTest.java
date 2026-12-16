package com.telvora.bff;

import com.telvora.bff.api.dto.PlanComparison;
import com.telvora.bff.client.RechargeServiceClient;
import com.telvora.bff.client.UpstreamProblemException;
import com.telvora.bff.service.PlanComparisonService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class PlanComparisonServiceTest {

    static final String BASE = "http://recharge-service";
    private final RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final PlanComparisonService service = new PlanComparisonService(new RechargeServiceClient(builder.build()));

    private void plan(String code, String name, String price, int days, double gb, String perDay) {
        server.expect(requestTo(BASE + "/api/v1/plans/" + code)).andRespond(withSuccess(
                "{\"planCode\":\"" + code + "\",\"name\":\"" + name + "\",\"price\":" + price + ",\"validityDays\":" + days
                        + ",\"dataPerDayGb\":" + gb + ",\"pricePerDay\":" + perDay + "}", MediaType.APPLICATION_JSON));
    }

    @Test
    void super719IsTheBestValuePerGb() {
        plan("TV-PP-299", "Unlimited 299", "299.00", 28, 1.5, "10.68");
        plan("TV-PP-479", "Value 479", "479.00", 56, 1.5, "8.55");
        plan("TV-PP-719", "Super 719", "719.00", 84, 2.0, "8.56");

        PlanComparison comparison = service.compare(List.of("TV-PP-299", "TV-PP-479", "TV-PP-719"));

        assertEquals("TV-PP-719", comparison.bestValuePlanCode());
        assertEquals(new BigDecimal("7.12"), comparison.plans().get(0).pricePerGb());   // 299 / 42 GB
        assertEquals(168.0, comparison.plans().get(2).totalDataGb());
        server.verify();
    }

    @Test
    void unknownPlanIsPassedOnAs404() {
        plan("TV-PP-299", "Unlimited 299", "299.00", 28, 1.5, "10.68");
        server.expect(requestTo(BASE + "/api/v1/plans/TV-PP-999")).andRespond(withStatus(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body("{\"title\":\"Resource not found\",\"status\":404,\"detail\":\"Plan TV-PP-999 not found\"}"));

        UpstreamProblemException e = assertThrows(UpstreamProblemException.class,
                () -> service.compare(List.of("TV-PP-299", "TV-PP-999")));
        assertEquals("Plan TV-PP-999 not found", e.getMessage());
    }
}
