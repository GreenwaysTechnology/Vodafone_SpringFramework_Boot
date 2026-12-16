package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RechargeControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void rechargeReturns201AndCanBeReadBack() throws Exception {
        MvcResult created = mvc.perform(post("/api/v1/recharges").header("X-Channel", "USSD")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500005","planCode":"TV-PP-479"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.channel").value("USSD"))
                .andExpect(jsonPath("$.transactionId").value(org.hamcrest.Matchers.startsWith("RCH-")))
                .andReturn();

        String location = created.getResponse().getHeader("Location");
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msisdn").value("9876500005"));
        mvc.perform(get("/api/v1/recharges").param("msisdn", "9876500005"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].planCode").value("TV-PP-479"));
    }

    @Test
    void missingChannelHeaderDefaultsToApp() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500002","planCode":"TV-PP-299"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/v1/recharges/")))
                .andExpect(jsonPath("$.channel").value("APP"));
    }

    @Test
    void unknownRechargeIs404() throws Exception {
        mvc.perform(get("/api/v1/recharges/99999")).andExpect(status().isNotFound());
    }

    @Test
    void suspendedSubscriberIs422ProblemDetail() throws Exception {
        mvc.perform(post("/api/v1/recharges").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"msisdn":"9876500004","planCode":"TV-PP-199"}"""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Recharge not allowed: 9876500004 is SUSPENDED"));
    }
}
