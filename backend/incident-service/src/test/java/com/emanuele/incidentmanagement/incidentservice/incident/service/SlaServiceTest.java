package com.emanuele.incidentmanagement.incidentservice.incident.service;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentPriority;
import org.junit.jupiter.api.Test;
import java.time.*;
import static org.assertj.core.api.Assertions.assertThat;
class SlaServiceTest {
    private final SlaService service=new SlaService();
    @Test void calculatesCriticalDeadline(){Instant created=Instant.parse("2026-09-10T10:00:00Z");assertThat(service.deadline(created, IncidentPriority.CRITICAL)).isEqualTo(Instant.parse("2026-09-10T14:00:00Z"));}
    @Test void detectsViolation(){assertThat(service.violated(Instant.parse("2026-09-10T14:00:01Z"),Instant.parse("2026-09-10T14:00:00Z"))).isTrue();}
}
