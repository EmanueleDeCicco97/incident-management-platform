package com.emanuele.incidentmanagement.notificationservice.email;

import com.emanuele.incidentmanagement.notificationservice.kafka.IncidentEvent;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentEmailNotificationServiceTest {
    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendsIncidentCreationEmailToAdminAndOperatorButNotViewer() throws Exception {
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);

        IncidentEmailNotificationService service = new IncidentEmailNotificationService(
            mailSender,
            properties(Map.of(
                "ADMIN", "admin@example.test",
                "OPERATOR", "operator@example.test",
                "VIEWER", "viewer@example.test")));
        IncidentEvent event = new IncidentEvent(
            UUID.randomUUID(), 1, "INCIDENT_CREATED", 42L, "Database unavailable",
            "CRITICAL", "OPEN", "admin", Instant.parse("2026-12-06T15:00:00Z"), "trace-123");

        service.sendIncidentUpdate(event);
        message.saveChanges();

        var recipients = message.getRecipients(jakarta.mail.Message.RecipientType.TO);
        assertEquals(2, recipients.length);
        assertEquals("admin@example.test", recipients[0].toString());
        assertEquals("operator@example.test", recipients[1].toString());
        assertEquals("New incident opened #42: Database unavailable", message.getSubject());
        assertTrue(message.getContent().toString().contains("A new incident has been opened."));
        verify(mailSender).send(message);
    }

    @Test
    void sendsUpdatesToEveryConfiguredRoleWithoutDuplicateAddresses() throws Exception {
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);

        IncidentEmailNotificationService service = new IncidentEmailNotificationService(
            mailSender,
            properties(Map.of(
                "ADMIN", "admin@example.test,shared@example.test",
                "OPERATOR", "shared@example.test;operator@example.test",
                "VIEWER", "")));
        IncidentEvent event = new IncidentEvent(
            UUID.randomUUID(), 1, "INCIDENT_UPDATED", 42L, "Database unavailable",
            "CRITICAL", "IN_PROGRESS", "operator", Instant.parse("2026-12-06T15:00:00Z"), "trace-123");

        service.sendIncidentUpdate(event);
        message.saveChanges();

        assertEquals(3, message.getRecipients(jakarta.mail.Message.RecipientType.TO).length);
        assertEquals("Incident #42: INCIDENT_UPDATED", message.getSubject());
        assertTrue(message.getContent().toString().contains("Title: Database unavailable"));
        assertTrue(message.getContent().toString().contains("Priority: CRITICAL"));
        assertTrue(message.getContent().toString().contains("Correlation ID: trace-123"));
        verify(mailSender).send(message);
    }

    private static EmailNotificationProperties properties(Map<String, String> recipientsByRole) {
        EmailNotificationProperties properties = new EmailNotificationProperties();
        properties.setFrom("notifications@example.test");
        properties.setRecipientsByRole(new LinkedHashMap<>(recipientsByRole));
        return properties;
    }
}
