package dev.yurii.api.audit;

import java.time.Instant;
import java.util.UUID;

public record Audit(
  UUID id,
  String name,
  AuditStatus status,
  Instant createdAt
) {
  public static Audit create(String name) {
    return new Audit(UUID.randomUUID(), name, AuditStatus.DRAFT, Instant.now());
  } 

  public Audit withStatus(AuditStatus newStatus) {
    return new Audit(id, name, newStatus, createdAt);
  }

  public Audit withName(String newName) {
    return new Audit(id, newName, status, createdAt);
  }
}
