package com.emanuele.incidentmanagement.notificationservice.email;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "app.email")
public class EmailNotificationProperties {
    private String from;
    private Map<String, String> recipientsByRole = new LinkedHashMap<>();

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public Map<String, String> getRecipientsByRole() {
        return recipientsByRole;
    }

    public void setRecipientsByRole(Map<String, String> recipientsByRole) {
        this.recipientsByRole = recipientsByRole;
    }
}
