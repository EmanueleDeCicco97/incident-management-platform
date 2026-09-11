package com.emanuele.incidentmanagement.incidentservice.incident.service;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
@Component
public class SlaScheduler {
    private static final Logger log=LoggerFactory.getLogger(SlaScheduler.class); private final IncidentService service;
    public SlaScheduler(IncidentService service){this.service=service;}
    @Scheduled(fixedDelayString="${app.sla-check-ms:60000}") public void check(){int count=service.markExpiredSlas();if(count>0)log.warn("SLA scheduler marked {} incident(s) as violated",count);}
}
