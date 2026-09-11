package com.emanuele.incidentmanagement.incidentservice.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.LinkedHashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ApiError> notFound(NotFoundException ex, HttpServletRequest req) { return build(404, "Not Found", ex.getMessage(), req, null); }
    @ExceptionHandler({BusinessRuleException.class, IllegalArgumentException.class})
    ResponseEntity<ApiError> badRequest(RuntimeException ex, HttpServletRequest req) { return build(400, "Bad Request", ex.getMessage(), req, null); }
    @ExceptionHandler({ConflictException.class, OptimisticLockingFailureException.class})
    ResponseEntity<ApiError> conflict(RuntimeException ex, HttpServletRequest req) { return build(409, "Conflict", ex.getMessage(), req, null); }
    @ExceptionHandler(DisabledException.class)
    ResponseEntity<ApiError> disabled(DisabledException ex, HttpServletRequest req) { return build(401, "Unauthorized", "User account is disabled", req, null); }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiError> unauthorized(AuthenticationException ex, HttpServletRequest req) { return build(401, "Unauthorized", "Invalid username or password", req, null); }
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiError> forbidden(AccessDeniedException ex, HttpServletRequest req) { return build(403, "Forbidden", "Operation not allowed", req, null); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var errors = new LinkedHashMap<String,String>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return build(400, "Bad Request", "Validation failed", req, errors);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> generic(Exception ex, HttpServletRequest req) { log.error("Unhandled server exception", ex); return build(500, "Internal Server Error", "Unexpected server error", req, null); }
    private ResponseEntity<ApiError> build(int status, String error, String message, HttpServletRequest req, java.util.Map<String,String> validation) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status, error, message, req.getRequestURI(), MDC.get("correlationId"), validation));
    }
}
