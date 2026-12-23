package dev.yurii.api.audit;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AuditClosedException extends RuntimeException {
  public AuditClosedException(UUID id) {
    super("Audit " + id + " is closed and cannot be edited");
  } 
}
