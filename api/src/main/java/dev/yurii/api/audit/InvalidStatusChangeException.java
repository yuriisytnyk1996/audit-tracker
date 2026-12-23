package dev.yurii.api.audit;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidStatusChangeException extends RuntimeException {
  public InvalidStatusChangeException(AuditStatus from, AuditStatus to) {
    super("Cannot change status from " + from + " to " + to);
  } 
}
