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
    public Optional<Incident> transition(long id, String target) {
        return Optional.ofNullable(incidents.computeIfPresent(id, (key, current) -> {
            boolean allowed = switch (current.status()) {
                case "CREATED" -> "IN_PROGRESS".equals(target);
                case "IN_PROGRESS" -> "RESOLVED".equals(target);
                default -> false;
            };
            if (!allowed) throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Invalid status transition");
            return new Incident(current.id(), current.service(), current.error(), target);
        }));
    }
    public java.util.List<Incident> list() {
        return incidents.values().stream().sorted(java.util.Comparator.comparingLong(Incident::id)).toList();
    }
    public Optional<Incident> find(long id) {
        return Optional.ofNullable(incidents.get(id));
    }
}
