package dev.yurii.api.audit;

public enum AuditStatus {
  DRAFT,
  ACTIVE,
  REPORTING,
  CLOSED;

  public boolean canMoveTo(AuditStatus next) {
    return switch (this) {
      case DRAFT -> next == ACTIVE;
      case ACTIVE -> next == REPORTING;
      case REPORTING -> next == CLOSED;
      case CLOSED -> false;
    };
  }
}