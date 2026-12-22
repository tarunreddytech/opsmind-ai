package com.opsmind.incident;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
@Service
public class IncidentService {
    private final AtomicLong ids = new AtomicLong();
    private final ConcurrentHashMap<Long, Incident> incidents = new ConcurrentHashMap<>();
    public Incident create(String service, String error) {
        Incident incident = new Incident(ids.incrementAndGet(), service, error, "CREATED");
        incidents.put(incident.id(), incident);
        return incident;
    }
    public Optional<Incident> find(long id) {
        return Optional.ofNullable(incidents.get(id));
    }
}
