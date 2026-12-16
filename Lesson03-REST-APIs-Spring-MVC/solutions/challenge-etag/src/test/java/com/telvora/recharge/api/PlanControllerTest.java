package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Calls the real controllers through MockMvc: the full DispatcherServlet, JSON conversion
 * and status codes, without opening a network port.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PlanControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsPlansCheapestFirstWithFilter() throws Exception {
        mvc.perform(get("/api/v1/plans").param("maxPrice", "300"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].planCode").value("TV-PP-199"))
                .andExpect(jsonPath("$[1].pricePerDay").value(10.68));
    }

    @Test
    void unknownPlanIs404() throws Exception {
        mvc.perform(get("/api/v1/plans/TV-PP-000")).andExpect(status().isNotFound());
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        mvc.perform(post("/api/v1/plans").header("X-Telvora-User", "catalog.admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planCode":"TV-PP-399","name":"Data Max 399","price":399.00,"validityDays":28,"dataPerDayGb":3.0}"""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/plans/TV-PP-399")))
                .andExpect(jsonPath("$.pricePerDay").value(14.25));
    }

    @Test
    void duplicateCodeIs409() throws Exception {
        mvc.perform(post("/api/v1/plans").header("X-Telvora-User", "catalog.admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planCode":"TV-PP-299","name":"Copy","price":1,"validityDays":1,"dataPerDayGb":0}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void updateThenDelete() throws Exception {
        mvc.perform(post("/api/v1/plans").header("X-Telvora-User", "catalog.admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"planCode":"TV-PP-901","name":"Trial 901","price":901,"validityDays":30,"dataPerDayGb":1}"""))
                .andExpect(status().isCreated());
        String etag = mvc.perform(get("/api/v1/plans/TV-PP-901")).andReturn().getResponse().getHeader("ETag");
        mvc.perform(put("/api/v1/plans/TV-PP-901").header("X-Telvora-User", "catalog.admin").header("If-Match", etag)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Trial 901","price":999.00,"validityDays":30,"dataPerDayGb":1}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(999.00));
        mvc.perform(delete("/api/v1/plans/TV-PP-901").header("X-Telvora-User", "catalog.admin"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/plans/TV-PP-901")).andExpect(status().isNotFound());
    }

    @Test
    void changesNeedTheUserHeader() throws Exception {
        mvc.perform(delete("/api/v1/plans/TV-PP-199")).andExpect(status().isBadRequest());
    }

    @Test
    void subscriberLookup() throws Exception {
        mvc.perform(get("/api/v1/subscribers/9876500001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Arjun Mehta"));
        mvc.perform(get("/api/v1/subscribers/9876500099")).andExpect(status().isNotFound());
    }
}
