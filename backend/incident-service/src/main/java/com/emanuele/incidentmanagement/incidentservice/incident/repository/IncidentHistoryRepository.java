package com.emanuele.incidentmanagement.incidentservice.incident.repository;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IncidentHistoryRepository extends JpaRepository<IncidentHistory, Long> {
    List<IncidentHistory> findByIncidentIdOrderByTimestampAsc(Long incidentId);
    boolean existsByPerformedById(Long performedById);
}
