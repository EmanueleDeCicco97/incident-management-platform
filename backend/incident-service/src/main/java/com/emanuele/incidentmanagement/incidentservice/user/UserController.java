package com.emanuele.incidentmanagement.incidentservice.user;

import com.emanuele.incidentmanagement.incidentservice.user.dto.*;
import com.emanuele.incidentmanagement.incidentservice.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service){this.service=service;}

    @GetMapping public List<UserResponse> list(){return service.list();}
    @PostMapping public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
    @PutMapping("/{id}") public UserResponse update(@PathVariable Long id,@Valid @RequestBody UpdateUserRequest r, Authentication auth){return service.update(id,r,auth.getName());}
    @PatchMapping("/{id}/role") public UserResponse role(@PathVariable Long id,@Valid @RequestBody ChangeRoleRequest r){return service.changeRole(id,r.role());}
    @PatchMapping("/{id}/enabled") public UserResponse enabled(@PathVariable Long id,@Valid @RequestBody SetUserEnabledRequest r,Authentication auth){return service.setEnabled(id,r.enabled(),auth.getName());}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id,Authentication auth){service.delete(id,auth.getName());}
}
