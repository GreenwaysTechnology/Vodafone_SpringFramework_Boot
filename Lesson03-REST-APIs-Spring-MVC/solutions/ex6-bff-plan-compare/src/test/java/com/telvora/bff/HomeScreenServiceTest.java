package com.telvora.bff;

import com.telvora.bff.api.dto.HomeScreen;
import com.telvora.bff.client.RechargeServiceClient;
import com.telvora.bff.service.HomeScreenService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * MockRestServiceServer replaces the network: the RestClient talks to scripted answers,
 * so the BFF's aggregation logic is tested without starting recharge-service.
 */
class HomeScreenServiceTest {

    static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-14T04:30:00Z"), ZoneId.of("Asia/Kolkata"));
    static final String BASE = "http://recharge-service";

    private final RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final HomeScreenService service =
            new HomeScreenService(new RechargeServiceClient(builder.build()), FIXED_CLOCK);

    @Test
    void buildsArjunsHomeScreenFromFourCalls() {
        server.expect(requestTo(BASE + "/api/v1/subscribers/9876500001")).andRespond(withSuccess("""
                {"msisdn":"9876500001","name":"Arjun Mehta","connectionType":"PREPAID","status":"ACTIVE",
                 "currentPlanCode":"TV-PP-199","validTill":"2026-12-17"}""", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/api/v1/recharges?msisdn=9876500001")).andRespond(withSuccess("""
                [{"id":5001,"transactionId":"RCH-5001","msisdn":"9876500001","planCode":"TV-PP-199","amount":199.00,
                  "validTill":"2026-12-17","paymentReference":"UPI-700001","channel":"APP","invoiceEmail":null,
                  "createdAt":"2026-11-19T05:00:00Z"}]""", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/api/v1/plans/TV-PP-199")).andRespond(withSuccess("""
                {"planCode":"TV-PP-199","name":"Smart 199","price":199.00,"validityDays":28,"dataPerDayGb":1.0,"pricePerDay":7.11}""",
                MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/api/v1/plans")).andRespond(withSuccess("""
                [{"planCode":"TV-PP-199","name":"Smart 199","price":199.00,"validityDays":28,"dataPerDayGb":1.0,"pricePerDay":7.11},
                 {"planCode":"TV-PP-299","name":"Unlimited 299","price":299.00,"validityDays":28,"dataPerDayGb":1.5,"pricePerDay":10.68},
                 {"planCode":"TV-PP-479","name":"Value 479","price":479.00,"validityDays":56,"dataPerDayGb":1.5,"pricePerDay":8.55},
                 {"planCode":"TV-PP-719","name":"Super 719","price":719.00,"validityDays":84,"dataPerDayGb":2.0,"pricePerDay":8.56}]""",
                MediaType.APPLICATION_JSON));

        HomeScreen home = service.home("9876500001");

        assertEquals("Hi Arjun", home.greeting());
        assertEquals(3, home.currentPlan().daysLeft());
        assertTrue(home.currentPlan().expiringSoon());
        assertEquals("RCH-5001", home.lastRecharge().transactionId());       // extra JSON fields were ignored
        assertEquals("TV-PP-479", home.suggestedPlans().get(0).planCode());  // best value first
        assertEquals("TV-PP-299", home.suggestedPlans().get(1).planCode());  // 719 costs more than 199 + 300
        server.verify();
    }
}
