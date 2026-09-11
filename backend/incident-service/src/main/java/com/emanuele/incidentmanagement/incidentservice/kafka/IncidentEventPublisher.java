package com.emanuele.incidentmanagement.incidentservice.kafka;

import com.emanuele.incidentmanagement.incidentservice.incident.model.Incident;
import org.slf4j.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.*;
import java.time.Instant;
import java.util.UUID;

@Component
public class IncidentEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(IncidentEventPublisher.class);
    private final KafkaTemplate<String, IncidentEvent> kafka;
    public IncidentEventPublisher(KafkaTemplate<String, IncidentEvent> kafka) { this.kafka=kafka; }
    public void publishAfterCommit(String type, Incident incident, String user) {
        String correlationId = MDC.get("correlationId");
        IncidentEvent event = new IncidentEvent(UUID.randomUUID(),1,type,incident.getId(),incident.getTitle(),incident.getPriority(),incident.getStatus(),user,Instant.now(),correlationId);
        Runnable send = () -> kafka.send("incident-events", String.valueOf(incident.getId()), event)
            .whenComplete((result, ex) -> { if (ex != null) log.error("Kafka publish failed eventType={} incidentId={}", type, incident.getId(), ex); else log.info("Kafka event published eventType={} incidentId={}", type, incident.getId()); });
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() { @Override public void afterCommit() { send.run(); } });
        } else send.run();
    }
}
