package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DailyLimitTest {

    @Autowired
    private MockMvc mvc;

    private static MockHttpServletRequestBuilder rechargeArjun() {
        return post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                .content("{\"msisdn\":\"9876500001\",\"planCode\":\"TV-PP-199\"}");
    }

    @Test
    void fourthRechargeOfTheDayIs429() throws Exception {
        for (int i = 0; i < 3; i++) {
            mvc.perform(rechargeArjun()).andExpect(status().isCreated());
        }
        String retryAfter = mvc.perform(rechargeArjun())
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.title").value("Too many recharges"))
                .andReturn().getResponse().getHeader("Retry-After");
        assertTrue(Long.parseLong(retryAfter) > 0 && Long.parseLong(retryAfter) <= 86_400);
    }
}
