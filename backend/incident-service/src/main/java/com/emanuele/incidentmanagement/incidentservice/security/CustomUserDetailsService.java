package com.emanuele.incidentmanagement.incidentservice.security;

import com.emanuele.incidentmanagement.incidentservice.user.repository.AppUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final AppUserRepository users;
    public CustomUserDetailsService(AppUserRepository users) { this.users = users; }
    @Override public UserDetails loadUserByUsername(String value) throws UsernameNotFoundException {
        var u = users.findByUsernameIgnoreCaseOrEmailIgnoreCase(value, value).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return User.withUsername(u.getUsername()).password(u.getPasswordHash()).roles(u.getRole().name()).disabled(!u.isEnabled()).build();
    }
}
