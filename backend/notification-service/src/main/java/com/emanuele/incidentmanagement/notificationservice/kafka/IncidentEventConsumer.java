package com.emanuele.incidentmanagement.notificationservice.kafka;

import com.emanuele.incidentmanagement.notificationservice.email.IncidentEmailNotificationService;
import org.slf4j.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class IncidentEventConsumer {
    private static final Logger log=LoggerFactory.getLogger(IncidentEventConsumer.class);
    private final IncidentEmailNotificationService notifications;

    public IncidentEventConsumer(IncidentEmailNotificationService notifications) {
        this.notifications = notifications;
    }

    @KafkaListener(topics="incident-events",groupId="notification-service")
    public void consume(IncidentEvent event){
        withCorrelation(event, () -> {
            notifications.sendIncidentUpdate(event);
            log.info("NOTIFICATION eventType={} incidentId={} priority={} status={} user={}",
                event.eventType(),event.incidentId(),event.priority(),event.status(),event.user());
        });
    }

    @KafkaListener(topics="incident-events-dlt",groupId="notification-service-dlt")
    public void dlt(IncidentEvent event){
        withCorrelation(event, () -> log.error("DLT event received eventId={} incidentId={} eventType={}",
            event.eventId(),event.incidentId(),event.eventType()));
    }

    private void withCorrelation(IncidentEvent event, Runnable action) {
        if (event.correlationId() != null && !event.correlationId().isBlank()) MDC.put("correlationId", event.correlationId());
        try { action.run(); } finally { MDC.remove("correlationId"); }
    }
}
