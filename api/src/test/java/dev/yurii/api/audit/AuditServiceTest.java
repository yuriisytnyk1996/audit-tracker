package dev.yurii.api.audit;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class AuditServiceTest {
  private final AuditService service = new AuditService(); 

  @Test
  void createsDraftAudit() {
    Audit audit = service.create("Shop");

    assertThat(audit.status()).isEqualTo(AuditStatus.DRAFT);
    assertThat(service.findById(audit.id())).contains(audit);
  }

  @Test
  void returnsEmptyForUnknownId() {
    assertThat(service.findById(UUID.randomUUID())).isEmpty();
  }

  @Test
  void withStatusKeepsId() {
    Audit draft = Audit.create("Shop");
    Audit active = draft.withStatus(AuditStatus.ACTIVE);

    assertThat(active.id()).isEqualTo((draft.id()));
    assertThat(active.status()).isEqualTo(AuditStatus.ACTIVE);
  }
}
