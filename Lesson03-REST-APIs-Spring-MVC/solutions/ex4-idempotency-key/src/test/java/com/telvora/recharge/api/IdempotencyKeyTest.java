package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IdempotencyKeyTest {

    @Autowired
    private MockMvc mvc;

    private static MockHttpServletRequestBuilder recharge(String key, String planCode) {
        return post("/api/v1/recharges").header("Idempotency-Key", key).contentType(MediaType.APPLICATION_JSON)
                .content("{\"msisdn\":\"9876500005\",\"planCode\":\"" + planCode + "\"}");
    }

    private int historySize() throws Exception {
        String json = mvc.perform(get("/api/v1/recharges").param("msisdn", "9876500005"))
                .andReturn().getResponse().getContentAsString();
        return json.split("\"transactionId\"").length - 1;
    }

    @Test
    void retryWithTheSameKeyChargesOnce() throws Exception {
        int before = historySize();
        String id = mvc.perform(recharge("app-7f3c9a", "TV-PP-719"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(recharge("app-7f3c9a", "TV-PP-719"))
                .andExpect(status().isOk())
                .andExpect(header().string("Idempotent-Replayed", "true"))
                .andExpect(jsonPath("$.id").value(Long.parseLong(id.substring(id.lastIndexOf('/') + 1))));

        assertEquals(before + 1, historySize());                               // charged once, not twice
    }

    @Test
    void sameKeyForADifferentRechargeIs409() throws Exception {
        mvc.perform(recharge("app-11aa22", "TV-PP-479")).andExpect(status().isCreated());
        mvc.perform(recharge("app-11aa22", "TV-PP-299"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Idempotency-Key conflict"));
    }
}
