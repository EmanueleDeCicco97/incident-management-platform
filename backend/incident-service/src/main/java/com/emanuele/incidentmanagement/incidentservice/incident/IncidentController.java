package com.emanuele.incidentmanagement.incidentservice.incident;

import com.emanuele.incidentmanagement.incidentservice.incident.dto.*;
import com.emanuele.incidentmanagement.incidentservice.incident.model.*;
import com.emanuele.incidentmanagement.incidentservice.incident.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

@RestController @RequestMapping("/api/incidents")
public class IncidentController {
    private final IncidentService service; public IncidentController(IncidentService service){this.service=service;}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PostMapping public ResponseEntity<IncidentResponse> create(@Valid @RequestBody IncidentCreateRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r,a.getName()));}
    @GetMapping("/{id}") public IncidentResponse get(@PathVariable Long id){return service.get(id);}
    @GetMapping public Page<IncidentResponse> list(@RequestParam(required=false) IncidentStatus status,@RequestParam(required=false) IncidentPriority priority,@RequestParam(required=false) Long assignedUserId,@RequestParam(required=false) String category,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) Instant createdFrom,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) Instant createdTo,@RequestParam(required=false) Boolean slaViolated,@RequestParam(required=false) String search,@PageableDefault(size=20,sort="createdAt",direction=Sort.Direction.DESC) Pageable pageable){return service.list(status,priority,assignedUserId,category,createdFrom,createdTo,slaViolated,search,pageable);}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PutMapping("/{id}") public IncidentResponse update(@PathVariable Long id,@Valid @RequestBody IncidentUpdateRequest r,Authentication a){return service.update(id,r,a.getName());}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id,Authentication a){service.delete(id,a.getName());return ResponseEntity.noContent().build();}
    @PreAuthorize("hasRole('ADMIN')") @PatchMapping("/{id}/assign") public IncidentResponse assign(@PathVariable Long id,@Valid @RequestBody AssignIncidentRequest r,Authentication a){return service.assign(id,r.userId(),a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PatchMapping("/{id}/take") public IncidentResponse take(@PathVariable Long id,Authentication a){return service.take(id,a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PatchMapping("/{id}/status") public IncidentResponse status(@PathVariable Long id,@Valid @RequestBody ChangeStatusRequest r,Authentication a){return service.changeStatus(id,r.status(),a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PatchMapping("/{id}/priority") public IncidentResponse priority(@PathVariable Long id,@Valid @RequestBody ChangePriorityRequest r,Authentication a){return service.changePriority(id,r.priority(),a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PatchMapping("/{id}/resolution") public IncidentResponse resolution(@PathVariable Long id,@Valid @RequestBody ResolutionRequest r,Authentication a){return service.setResolution(id,r.resolution(),a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PostMapping("/{id}/resolve") public IncidentResponse resolve(@PathVariable Long id,@Valid @RequestBody ResolutionRequest r,Authentication a){return service.resolve(id,r.resolution(),a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PostMapping("/{id}/close") public IncidentResponse close(@PathVariable Long id,Authentication a){return service.close(id,a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PostMapping("/{id}/reopen") public IncidentResponse reopen(@PathVariable Long id,Authentication a){return service.reopen(id,a.getName());}
    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')") @PostMapping("/{id}/comments") public ResponseEntity<CommentResponse> comment(@PathVariable Long id,@Valid @RequestBody CommentRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(service.comment(id,r.content(),a.getName()));}
    @GetMapping("/{id}/comments") public List<CommentResponse> comments(@PathVariable Long id){return service.comments(id);}
    @GetMapping("/{id}/history") public List<HistoryResponse> history(@PathVariable Long id){return service.history(id);}
    @GetMapping("/statistics") public IncidentStatisticsResponse stats(){return service.statistics();}
}
