package com.opsmind.incident;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentService service;
    public IncidentController(IncidentService service) { this.service = service; }
    public record CreateRequest(@NotBlank String service, @NotBlank String error) {}
    @PostMapping
    public ResponseEntity<Incident> create(@Valid @RequestBody CreateRequest request) {
        Incident incident = service.create(request.service(), request.error());
        return ResponseEntity.created(URI.create("/api/incidents/" + incident.id())).body(incident);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Incident> find(@PathVariable long id) {
        return ResponseEntity.of(service.find(id));
    }
}
