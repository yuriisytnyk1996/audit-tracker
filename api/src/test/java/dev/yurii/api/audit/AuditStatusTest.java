package dev.yurii.api.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;

class AuditStatusTest {
  private static final Map<AuditStatus, AuditStatus> ALLOWED = Map.of(
    AuditStatus.DRAFT, AuditStatus.ACTIVE,
    AuditStatus.ACTIVE, AuditStatus.REPORTING,
    AuditStatus.REPORTING, AuditStatus.CLOSED
  );

  @Test
  void onlyMovesOneStepForward() {
    for (AuditStatus from : AuditStatus.values()) {
      for (AuditStatus to : AuditStatus.values()) {
        assertThat(from.canMoveTo(to))
          .as("%s -> %s", from, to)
          .isEqualTo(ALLOWED.get(from) == to);
      }
    }
  }
}
