package com.emanuele.incidentmanagement.incidentservice.incident.dto;
public record IncidentStatisticsResponse(long total, long open, long assigned, long inProgress, long waiting, long resolved, long closed, long slaViolated, long critical) {}
