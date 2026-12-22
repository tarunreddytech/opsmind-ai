package com.opsmind.incident;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class IncidentServiceTest {
    @Test void createsAndRetrievesIncident() {
        var service = new IncidentService();
        var incident = service.create("payment-service", "Synthetic connection failure");
        assertEquals("CREATED", incident.status());
        assertEquals(incident, service.find(incident.id()).orElseThrow());
        assertTrue(service.find(-1).isEmpty());
        assertNotEquals(incident.id(), service.create("demo", "test").id());
    }
}
