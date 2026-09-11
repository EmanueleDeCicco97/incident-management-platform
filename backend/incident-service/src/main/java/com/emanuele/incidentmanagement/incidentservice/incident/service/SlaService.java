package com.emanuele.incidentmanagement.incidentservice.incident.service;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentPriority;
import org.springframework.stereotype.Service;
import java.time.*;
@Service
public class SlaService {
    public Duration durationFor(IncidentPriority p) { return switch (p) { case CRITICAL -> Duration.ofHours(4); case HIGH -> Duration.ofHours(8); case MEDIUM -> Duration.ofHours(24); case LOW -> Duration.ofHours(72); }; }
    public Instant deadline(Instant createdAt, IncidentPriority priority) { return createdAt.plus(durationFor(priority)); }
    public boolean violated(Instant resolvedAt, Instant deadline) { return resolvedAt.isAfter(deadline); }
}
