package com.emanuele.incidentmanagement.incidentservice.incident.service;
import com.emanuele.incidentmanagement.incidentservice.incident.model.*;
import org.springframework.data.jpa.domain.Specification;
import java.time.Instant;
public final class IncidentSpecifications {
    private IncidentSpecifications() {}
    public static Specification<Incident> filters(IncidentStatus status, IncidentPriority priority, Long assignedUserId, String category,
        Instant createdFrom, Instant createdTo, Boolean slaViolated, String search) {
        return (root, query, cb) -> {
            var p = cb.conjunction();
            if(status!=null) p=cb.and(p,cb.equal(root.get("status"),status));
            if(priority!=null) p=cb.and(p,cb.equal(root.get("priority"),priority));
            if(assignedUserId!=null) p=cb.and(p,cb.equal(root.get("assignedTo").get("id"),assignedUserId));
            if(category!=null && !category.isBlank()) p=cb.and(p,cb.equal(cb.lower(root.get("category")),category.toLowerCase()));
            if(createdFrom!=null) p=cb.and(p,cb.greaterThanOrEqualTo(root.get("createdAt"),createdFrom));
            if(createdTo!=null) p=cb.and(p,cb.lessThanOrEqualTo(root.get("createdAt"),createdTo));
            if(slaViolated!=null) p=cb.and(p,cb.equal(root.get("slaViolated"),slaViolated));
            if(search!=null && !search.isBlank()) { String s="%"+search.toLowerCase()+"%"; p=cb.and(p,cb.or(cb.like(cb.lower(root.get("title")),s),cb.like(cb.lower(root.get("description")),s))); }
            return p;
        };
    }
}
