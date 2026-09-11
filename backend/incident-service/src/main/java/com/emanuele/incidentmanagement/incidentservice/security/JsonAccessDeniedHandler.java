package com.emanuele.incidentmanagement.incidentservice.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class JsonAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write(json(403, "Forbidden", "Operation not allowed", request.getRequestURI()));
    }

    private String json(int status, String error, String message, String path) {
        return "{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
            + ",\"error\":\"" + escape(error) + "\",\"message\":\"" + escape(message)
            + "\",\"path\":\"" + escape(path) + "\",\"correlationId\":\"" + escape(MDC.get("correlationId")) + "\"}";
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
