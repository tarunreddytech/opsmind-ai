package com.opsmind.incident;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class IncidentService {
    private final AtomicLong ids = new AtomicLong();
    private final ConcurrentHashMap<Long, Incident> incidents = new ConcurrentHashMap<>();
    private final JdbcTemplate jdbc;
    private static final RowMapper<Incident> ROW = (r,n) -> new Incident(r.getLong("id"),r.getString("service"),r.getString("error"),r.getString("status"));
    public IncidentService() { this.jdbc = null; }
    @Autowired public IncidentService(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Incident create(String service, String error) {
        if (jdbc != null) {
            var keys = new GeneratedKeyHolder();
            jdbc.update(c -> {
                var p = c.prepareStatement("INSERT INTO incidents(service,error,status) VALUES (?,?,?)",new String[]{"id"});
                p.setString(1,service); p.setString(2,error); p.setString(3,"CREATED"); return p;
            },keys);
            return new Incident(Objects.requireNonNull(keys.getKey()).longValue(),service,error,"CREATED");
        }
        var incident = new Incident(ids.incrementAndGet(),service,error,"CREATED");
        incidents.put(incident.id(),incident); return incident;
    }
    private Incident next(Incident current,String target) {
        boolean allowed = switch(current.status()) {
            case "CREATED" -> "IN_PROGRESS".equals(target);
            case "IN_PROGRESS" -> "RESOLVED".equals(target);
            default -> false;
        };
        if (!allowed) throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid status transition");
        return new Incident(current.id(),current.service(),current.error(),target);
    }
    public Optional<Incident> transition(long id,String target) {
        if (jdbc == null) return Optional.ofNullable(incidents.computeIfPresent(id,(k,v)->next(v,target)));
        var current = find(id);
        if (current.isEmpty()) return Optional.empty();
        var updated = next(current.get(),target);
        if (jdbc.update("UPDATE incidents SET status=? WHERE id=? AND status=?",target,id,current.get().status()) != 1)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Concurrent status change");
        return Optional.of(updated);
    }
    public List<Incident> list() {
        if (jdbc != null) return jdbc.query("SELECT * FROM incidents ORDER BY id",ROW);
        return incidents.values().stream().sorted(Comparator.comparingLong(Incident::id)).toList();
    }
    public Optional<Incident> find(long id) {
        if (jdbc != null) return jdbc.query("SELECT * FROM incidents WHERE id=?",ROW,id).stream().findFirst();
        return Optional.ofNullable(incidents.get(id));
    }
}
