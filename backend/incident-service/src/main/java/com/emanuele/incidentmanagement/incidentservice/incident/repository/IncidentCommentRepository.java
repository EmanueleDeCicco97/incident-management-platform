package com.emanuele.incidentmanagement.incidentservice.incident.repository;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IncidentCommentRepository extends JpaRepository<IncidentComment, Long> {
    List<IncidentComment> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
    boolean existsByAuthorId(Long authorId);
}
