package com.emanuele.incidentmanagement.incidentservice.incident.service;
import com.emanuele.incidentmanagement.incidentservice.common.exception.BusinessRuleException;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentStatus;
import org.springframework.stereotype.Component;
import java.util.*;
@Component
public class StatusTransitionPolicy {
    private static final Map<IncidentStatus, Set<IncidentStatus>> ALLOWED = Map.of(
        IncidentStatus.OPEN, Set.of(IncidentStatus.ASSIGNED, IncidentStatus.IN_PROGRESS),
        IncidentStatus.ASSIGNED, Set.of(IncidentStatus.IN_PROGRESS, IncidentStatus.WAITING, IncidentStatus.RESOLVED),
        IncidentStatus.IN_PROGRESS, Set.of(IncidentStatus.WAITING, IncidentStatus.RESOLVED),
        IncidentStatus.WAITING, Set.of(IncidentStatus.IN_PROGRESS, IncidentStatus.RESOLVED),
        IncidentStatus.RESOLVED, Set.of(IncidentStatus.CLOSED, IncidentStatus.OPEN),
        IncidentStatus.CLOSED, Set.of(IncidentStatus.OPEN));
    public void validate(IncidentStatus from, IncidentStatus to) {
        if (from == to) return;
        if (!ALLOWED.getOrDefault(from, Set.of()).contains(to)) throw new BusinessRuleException("Invalid status transition: %s -> %s".formatted(from,to));
    }
}
