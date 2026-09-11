package com.emanuele.incidentmanagement.incidentservice.common.web;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilterBase {
    public static final String HEADER = "X-Correlation-ID";
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String value = request.getHeader(HEADER);
        if (value == null || value.isBlank() || value.length() > 100) value = UUID.randomUUID().toString();
        MDC.put("correlationId", value);
        response.setHeader(HEADER, value);
        try { chain.doFilter(request, response); } finally { MDC.remove("correlationId"); }
    }
}
