package com.emanuele.incidentmanagement.incidentservice.config;

import com.emanuele.incidentmanagement.incidentservice.user.dto.CreateUserRequest;
import com.emanuele.incidentmanagement.incidentservice.user.model.UserRole;
import com.emanuele.incidentmanagement.incidentservice.user.repository.AppUserRepository;
import com.emanuele.incidentmanagement.incidentservice.user.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.bootstrap.enabled", havingValue = "true")
public class BootstrapUserInitializer {

    @Bean
    CommandLineRunner bootstrapUsers(
            AppUserRepository repository,
            UserService userService,
            @Value("${app.bootstrap.admin-password:}") String adminPassword,
            @Value("${app.bootstrap.operator-password:}") String operatorPassword,
            @Value("${app.bootstrap.viewer-password:}") String viewerPassword) {

        return args -> {
            requirePassword("BOOTSTRAP_ADMIN_PASSWORD", adminPassword);
            requirePassword("BOOTSTRAP_OPERATOR_PASSWORD", operatorPassword);
            requirePassword("BOOTSTRAP_VIEWER_PASSWORD", viewerPassword);

            createIfMissing(repository, userService, new CreateUserRequest(
                    "admin",
                    "admin@incident.local",
                    adminPassword,
                    "System",
                    "Administrator",
                    UserRole.ADMIN));

            createIfMissing(repository, userService, new CreateUserRequest(
                    "operator",
                    "operator@incident.local",
                    operatorPassword,
                    "Default",
                    "Operator",
                    UserRole.OPERATOR));

            createIfMissing(repository, userService, new CreateUserRequest(
                    "viewer",
                    "viewer@incident.local",
                    viewerPassword,
                    "Default",
                    "Viewer",
                    UserRole.VIEWER));
        };
    }

    private void createIfMissing(AppUserRepository repository, UserService userService, CreateUserRequest request) {
        if (!repository.existsByUsernameIgnoreCase(request.username())) {
            userService.create(request);
        }
    }

    private void requirePassword(String variableName, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(variableName + " must be configured when bootstrap users are enabled");
        }
    }
}
