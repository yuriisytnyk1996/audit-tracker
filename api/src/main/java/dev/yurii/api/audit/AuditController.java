package dev.yurii.api.audit;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/audits")
public class AuditController {
  private final AuditService auditService; 

  public AuditController(AuditService auditService) {
    this.auditService = auditService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Audit create(@Valid @RequestBody CreateAuditRequest request) {
    return auditService.create(request.name());
  }

  @GetMapping
  public List<Audit> findAll() {
    return auditService.findAll();
  }

  @GetMapping("/{id}")
  public Audit findById(@PathVariable UUID id) {
    return auditService.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    if (!auditService.delete(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
  }

  @PatchMapping("/{id}")
  public Audit rename(@PathVariable UUID id, @Valid @RequestBody UpdateAuditRequest request) {
    return auditService.rename(id, request.name()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @PutMapping("/{id}/status")
  public Audit changeStatus(@PathVariable UUID id, @Valid @RequestBody ChangeStatusRequest request) {
    return auditService.changeStatus(id, request.status()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }
}
