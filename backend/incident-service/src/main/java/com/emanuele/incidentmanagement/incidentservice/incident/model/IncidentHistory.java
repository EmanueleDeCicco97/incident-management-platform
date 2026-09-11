package com.emanuele.incidentmanagement.incidentservice.incident.model;

import com.emanuele.incidentmanagement.incidentservice.user.model.AppUser;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "incident_history")
public class IncidentHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "incident_id", nullable = false) private Incident incident;
    @Column(nullable = false, length = 80) private String action;
    @Column(name = "old_value", columnDefinition = "text") private String oldValue;
    @Column(name = "new_value", columnDefinition = "text") private String newValue;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "performed_by_id", nullable = false) private AppUser performedBy;
    @Column(nullable = false, updatable = false) private Instant timestamp;
    @PrePersist void onCreate() { timestamp = Instant.now(); }
    public Long getId() { return id; }
    public Incident getIncident() { return incident; }
    public void setIncident(Incident incident) { this.incident = incident; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }
    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }
    public AppUser getPerformedBy() { return performedBy; }
    public void setPerformedBy(AppUser performedBy) { this.performedBy = performedBy; }
    public Instant getTimestamp() { return timestamp; }
}
