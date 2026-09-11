package com.emanuele.incidentmanagement.incidentservice.auth;

import com.emanuele.incidentmanagement.incidentservice.auth.dto.*;
import com.emanuele.incidentmanagement.incidentservice.security.JwtService;
import com.emanuele.incidentmanagement.incidentservice.user.repository.AppUserRepository;
import com.emanuele.incidentmanagement.incidentservice.user.service.UserService;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final AppUserRepository users;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authManager,
            JwtService jwt,
            AppUserRepository users,
            UserService userService,
            PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.jwt = jwt;
        this.users = users;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        // Check credentials first. This deliberately avoids exposing the disabled
        // status when the supplied username/password combination is not valid.
        var user = users.findByUsernameIgnoreCaseOrEmailIgnoreCase(
                        request.usernameOrEmail(), request.usernameOrEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        // Only after valid credentials do we disclose that the account is disabled.
        if (!user.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }

        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password()));
        UserDetails details = (UserDetails) auth.getPrincipal();

        return new LoginResponse(
                jwt.generate(details),
                "Bearer",
                jwt.expirationSeconds(),
                userService.toResponse(user));
    }
}
