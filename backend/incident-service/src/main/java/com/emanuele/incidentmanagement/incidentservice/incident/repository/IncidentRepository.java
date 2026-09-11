package com.emanuele.incidentmanagement.incidentservice.incident.repository;
import com.emanuele.incidentmanagement.incidentservice.incident.model.Incident;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.time.Instant;
import java.util.List;
public interface IncidentRepository extends JpaRepository<Incident, Long>, JpaSpecificationExecutor<Incident> {
    List<Incident> findBySlaViolatedFalseAndSlaDeadlineBeforeAndStatusNotIn(Instant now, List<IncidentStatus> excludedStatuses);
    long countByStatus(IncidentStatus status);
    long countBySlaViolatedTrue();
    boolean existsByCreatedByIdOrAssignedToId(Long createdById, Long assignedToId);
}
