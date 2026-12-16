package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class KnownPlanCodeTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void unknownPlanIsAFieldError() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500005","planCode":"TV-PP-999"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("planCode"))
                .andExpect(jsonPath("$.errors[0].message").value("is not in the Telvora catalogue"));
    }

    @Test
    void knownPlanPasses() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500005","planCode":"TV-PP-719"}"""))
                .andExpect(status().isCreated());
    }
}
