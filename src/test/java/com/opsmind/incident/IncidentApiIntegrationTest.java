package com.opsmind.incident;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentApiIntegrationTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void createsAndRetrievesIncident() throws Exception {
        String location = mvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"service":"demo-service","error":"Synthetic timeout"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("demo-service"))
                .andExpect(jsonPath("$.error").value("Synthetic timeout"));
    }

    @Test
    void rejectsBlankService() throws Exception {
        mvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"service":" ","error":"Synthetic timeout"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid incident request"))
                .andExpect(jsonPath("$.errors[0].field").value("service"));
    }

    @Test
    void rejectsBlankError() throws Exception {
        mvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"service":"demo-service","error":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("error"));
    }

    @Test
    void returnsNotFoundForUnknownIncident() throws Exception {
        mvc.perform(get("/api/incidents/-1"))
                .andExpect(status().isNotFound());
    }
}
