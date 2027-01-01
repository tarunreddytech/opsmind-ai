package com.opsmind.incident;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentLifecycleIntegrationTest {
    @Autowired MockMvc mvc;

    private String createIncident() throws Exception {
        return mvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"service\":\"demo-service\",\"error\":\"Synthetic timeout\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private org.springframework.test.web.servlet.ResultActions transition(String location, String target) throws Exception {
        return mvc.perform(patch(location + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"" + target + "\"}"));
    }

    @Test void followsLifecycleAndRejectsReopening() throws Exception {
        String location = createIncident();
        transition(location, "IN_PROGRESS").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        transition(location, "RESOLVED").andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
        transition(location, "CREATED").andExpect(status().isConflict());
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test void rejectsSkippingInvestigation() throws Exception {
        String location = createIncident();
        transition(location, "RESOLVED").andExpect(status().isConflict());
        mvc.perform(get(location)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test void unknownIncidentReturnsNotFound() throws Exception {
        transition("/api/incidents/-1", "IN_PROGRESS").andExpect(status().isNotFound());
    }
}
