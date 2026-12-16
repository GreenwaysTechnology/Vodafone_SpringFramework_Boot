package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Every error comes back as application/problem+json with the right status. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiErrorHandlingTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void invalidRechargeIs400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"98765","planCode":"","invoiceEmail":"arjun.mehta"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://api.telvora.example/problems/invalid-request"))
                .andExpect(jsonPath("$.errors.length()").value(3))
                .andExpect(jsonPath("$.errors[0].field").value("invoiceEmail"))
                .andExpect(jsonPath("$.errors[1].message").value("must be a 10-digit mobile number"))
                .andExpect(jsonPath("$.instance").value("/api/v1/recharges"));
    }

    @Test
    void unknownSubscriberIs404() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500099","planCode":"TV-PP-299"}"""))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Subscriber 9876500099 not found"));
    }

    @Test
    void postpaidIs422() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500003","planCode":"TV-PP-299"}"""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Recharge rejected"));
    }

    @Test
    void unknownPlanAndRechargeAre404() throws Exception {
        mvc.perform(get("/api/v1/plans/TV-PP-000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Plan TV-PP-000 not found"))
                .andExpect(jsonPath("$.instance").value("/api/v1/plans/TV-PP-000"));
        mvc.perform(get("/api/v1/recharges/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Recharge 99999 not found"));
    }

    @Test
    void springMvcErrorsAreProblemDetailsToo() throws Exception {
        mvc.perform(delete("/api/v1/plans/TV-PP-199"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Required header 'X-Telvora-User' is not present."))
                .andExpect(jsonPath("$.instance").value("/api/v1/plans/TV-PP-199"));
        mvc.perform(get("/api/v1/recharges/RCH-5001"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(delete("/api/v1/recharges/5001"))
                .andExpect(status().isMethodNotAllowed());
    }
}
