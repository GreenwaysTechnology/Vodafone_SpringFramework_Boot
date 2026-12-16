package com.telvora.recharge.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PlanEtagTest {

    @Autowired
    private MockMvc mvc;

    private static MockHttpServletRequestBuilder changeSuper719(String price) {
        return put("/api/v1/plans/TV-PP-719").header("X-Telvora-User", "catalog.admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Super 719\",\"price\":" + price + ",\"validityDays\":84,\"dataPerDayGb\":2.0}");
    }

    @Test
    void conditionalGetAndOptimisticPut() throws Exception {
        String etag = mvc.perform(get("/api/v1/plans/TV-PP-719"))
                .andExpect(status().isOk()).andReturn().getResponse().getHeader("ETag");

        mvc.perform(get("/api/v1/plans/TV-PP-719").header("If-None-Match", etag))
                .andExpect(status().isNotModified());                           // 304, no body
        mvc.perform(changeSuper719("699.00"))
                .andExpect(status().isPreconditionRequired());                  // 428, no If-Match

        String newEtag = mvc.perform(changeSuper719("699.00").header("If-Match", etag))
                .andExpect(status().isOk()).andReturn().getResponse().getHeader("ETag");
        assertNotEquals(etag, newEtag);

        mvc.perform(changeSuper719("689.00").header("If-Match", etag))      // someone uses the OLD ETag
                .andExpect(status().isPreconditionFailed());                    // 412
    }
}
