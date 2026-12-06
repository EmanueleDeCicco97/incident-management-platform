package com.emanuele.incidentmanagement.notificationservice.email;

import com.emanuele.incidentmanagement.notificationservice.kafka.IncidentEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class IncidentEmailNotificationService {
    private static final Logger log = LoggerFactory.getLogger(IncidentEmailNotificationService.class);
    private static final Set<String> ROLES = Set.of("ADMIN", "OPERATOR", "VIEWER");

    private final JavaMailSender mailSender;
    private final String from;
    private final Map<String, List<String>> recipientsByRole;

    public IncidentEmailNotificationService(JavaMailSender mailSender, EmailNotificationProperties properties) {
        this.mailSender = mailSender;
        this.from = validateAddress(properties.getFrom(), "sender");
        this.recipientsByRole = resolveRecipients(properties.getRecipientsByRole());
        if (recipientsByRole.values().stream().allMatch(List::isEmpty)) {
            throw new IllegalStateException("Configure at least one recipient in app.email.recipients-by-role");
        }
    }

    public void sendIncidentUpdate(IncidentEvent event) {
        List<String> recipients = recipientsFor(event);
        if (recipients.isEmpty()) {
            throw new IllegalStateException(
                "No email recipients configured for eventType=" + event.eventType());
        }
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(recipients.toArray(String[]::new));
            helper.setSubject(subject(event));
            helper.setText(formatBody(event), false);
            mailSender.send(message);
        } catch (MessagingException exception) {
            throw new IllegalStateException(
                "Unable to compose incident notification for incidentId=" + event.incidentId(), exception);
        }
        log.info("Incident email sent eventType={} incidentId={} recipientCount={}",
            event.eventType(), event.incidentId(), recipients.size());
    }

    private List<String> recipientsFor(IncidentEvent event) {
        List<String> roles = "INCIDENT_CREATED".equals(event.eventType())
            ? List.of("ADMIN", "OPERATOR")
            : List.copyOf(ROLES);
        Map<String, String> uniqueRecipients = new LinkedHashMap<>();
        for (String role : roles) {
            for (String address : recipientsByRole.getOrDefault(role, List.of())) {
                uniqueRecipients.putIfAbsent(address.toLowerCase(Locale.ROOT), address);
            }
        }
        return new ArrayList<>(uniqueRecipients.values());
    }

    private static Map<String, List<String>> resolveRecipients(Map<String, String> configuredRecipients) {
        Map<String, List<String>> recipientsByRole = new LinkedHashMap<>();
        configuredRecipients.forEach((role, configuredAddresses) -> {
            String normalizedRole = role.toUpperCase(Locale.ROOT);
            if (!ROLES.contains(normalizedRole)) {
                throw new IllegalStateException("Unsupported notification recipient role: " + role);
            }
            if (configuredAddresses == null || configuredAddresses.isBlank()) {
                recipientsByRole.put(normalizedRole, List.of());
                return;
            }
            Map<String, String> uniqueRecipients = new LinkedHashMap<>();
            for (String address : configuredAddresses.split("[,;]")) {
                if (!address.isBlank()) {
                    String validated = validateAddress(address.trim(), "recipient role " + normalizedRole);
                    uniqueRecipients.putIfAbsent(validated.toLowerCase(Locale.ROOT), validated);
                }
            }
            recipientsByRole.put(normalizedRole, List.copyOf(uniqueRecipients.values()));
        });
        ROLES.forEach(role -> recipientsByRole.putIfAbsent(role, List.of()));
        return Map.copyOf(recipientsByRole);
    }

    private static String validateAddress(String address, String setting) {
        if (address == null || address.isBlank()) {
            throw new IllegalStateException("Configure a valid email address for " + setting);
        }
        try {
            InternetAddress parsed = new InternetAddress(address.trim());
            parsed.validate();
            return parsed.getAddress();
        } catch (AddressException exception) {
            throw new IllegalStateException("Invalid email address configured for " + setting, exception);
        }
    }

    private static String formatBody(IncidentEvent event) {
        StringBuilder body = new StringBuilder()
            .append("INCIDENT_CREATED".equals(event.eventType())
                ? "A new incident has been opened."
                : "An incident was updated.")
            .append(System.lineSeparator()).append(System.lineSeparator())
            .append("Event: ").append(value(event.eventType())).append(System.lineSeparator())
            .append("Incident ID: ").append(value(event.incidentId())).append(System.lineSeparator())
            .append("Title: ").append(value(event.incidentTitle())).append(System.lineSeparator())
            .append("Priority: ").append(value(event.priority())).append(System.lineSeparator())
            .append("Status: ").append(value(event.status())).append(System.lineSeparator())
            .append("Updated by: ").append(value(event.user())).append(System.lineSeparator())
            .append("Time: ").append(value(event.timestamp()));
        if (event.correlationId() != null && !event.correlationId().isBlank()) {
            body.append(System.lineSeparator()).append("Correlation ID: ").append(event.correlationId());
        }
        return body.toString();
    }

    private static String subject(IncidentEvent event) {
        if ("INCIDENT_CREATED".equals(event.eventType())) {
            return "New incident opened #%s: %s".formatted(event.incidentId(), value(event.incidentTitle()));
        }
        return "Incident #%s: %s".formatted(event.incidentId(), event.eventType());
    }

    private static String value(Object value) {
        return value == null ? "N/A" : value.toString();
    }
}
