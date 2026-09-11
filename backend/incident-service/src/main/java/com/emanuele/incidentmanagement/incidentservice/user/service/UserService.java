package com.emanuele.incidentmanagement.incidentservice.user.service;

import com.emanuele.incidentmanagement.incidentservice.common.exception.*;
import com.emanuele.incidentmanagement.incidentservice.incident.repository.*;
import com.emanuele.incidentmanagement.incidentservice.user.dto.*;
import com.emanuele.incidentmanagement.incidentservice.user.model.*;
import com.emanuele.incidentmanagement.incidentservice.user.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class UserService {
    private final AppUserRepository repo;
    private final PasswordEncoder encoder;
    private final IncidentRepository incidents;
    private final IncidentCommentRepository comments;
    private final IncidentHistoryRepository history;

    public UserService(AppUserRepository repo, PasswordEncoder encoder, IncidentRepository incidents, IncidentCommentRepository comments, IncidentHistoryRepository history) {
        this.repo=repo; this.encoder=encoder; this.incidents=incidents; this.comments=comments; this.history=history;
    }

    @Transactional(readOnly=true)
    public List<UserResponse> list() { return repo.findAll().stream().map(this::toResponse).toList(); }

    @Transactional
    public UserResponse create(CreateUserRequest r) {
        ensureUsernameAvailable(r.username(), null);
        ensureEmailAvailable(r.email(), null);
        AppUser u = new AppUser();
        u.setUsername(r.username().trim());
        u.setEmail(r.email().trim());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setFirstName(r.firstName().trim());
        u.setLastName(r.lastName().trim());
        u.setRole(r.role());
        u.setEnabled(true);
        return toResponse(repo.saveAndFlush(u));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest r, String actor) {
        AppUser u = find(id);
        ensureUsernameAvailable(r.username(), id);
        ensureEmailAvailable(r.email(), id);
        u.setUsername(r.username().trim());
        u.setEmail(r.email().trim());
        u.setFirstName(r.firstName().trim());
        u.setLastName(r.lastName().trim());
        u.setRole(r.role());
        if (r.password() != null && !r.password().isBlank()) u.setPasswordHash(encoder.encode(r.password()));
        return toResponse(repo.saveAndFlush(u));
    }

    @Transactional
    public UserResponse changeRole(Long id, UserRole role) {
        AppUser u = find(id);
        u.setRole(role);
        return toResponse(repo.saveAndFlush(u));
    }

    @Transactional
    public UserResponse setEnabled(Long id, boolean enabled, String actor) {
        AppUser u = find(id);
        if (!enabled && u.getUsername().equalsIgnoreCase(actor)) throw new BusinessRuleException("You cannot disable your own account");
        u.setEnabled(enabled);
        return toResponse(repo.saveAndFlush(u));
    }

    @Transactional
    public void delete(Long id, String actor) {
        AppUser u = find(id);
        if (u.getUsername().equalsIgnoreCase(actor)) throw new BusinessRuleException("You cannot delete your own account");
        boolean referenced = incidents.existsByCreatedByIdOrAssignedToId(id,id) || comments.existsByAuthorId(id) || history.existsByPerformedById(id);
        if (referenced) throw new ConflictException("User has incident activity and cannot be deleted. Disable the account instead.");
        repo.delete(u);
        repo.flush();
    }

    @Transactional(readOnly=true)
    public AppUser find(Long id) { return repo.findById(id).orElseThrow(() -> new NotFoundException("User %d not found".formatted(id))); }

    @Transactional(readOnly=true)
    public AppUser findByUsername(String username) { return repo.findByUsernameIgnoreCase(username).orElseThrow(() -> new NotFoundException("User not found")); }

    public UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(),u.getUsername(),u.getEmail(),u.getFirstName(),u.getLastName(),u.getRole(),u.isEnabled(),u.getCreatedAt(),u.getUpdatedAt());
    }

    private void ensureUsernameAvailable(String username, Long currentId) {
        repo.findByUsernameIgnoreCase(username.trim()).filter(user -> currentId == null || !user.getId().equals(currentId))
            .ifPresent(user -> { throw new ConflictException("Username already exists"); });
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repo.findByEmailIgnoreCase(email.trim()).filter(user -> currentId == null || !user.getId().equals(currentId))
            .ifPresent(user -> { throw new ConflictException("Email already exists"); });
    }
}
