package dev.yurii.api.audit;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
  private final Map<UUID, Audit> audits = new ConcurrentHashMap<>();

  public Audit create(String name) {
    Audit audit = Audit.create(name);
    audits.put(audit.id(), audit);
    return audit;
  }

  public List<Audit> findAll() {
    return List.copyOf(audits.values());
  }

  public Optional<Audit> findById(UUID id) {
    return Optional.ofNullable(audits.get(id));
  }

  public boolean delete(UUID id) {
    if (!audits.containsKey(id)) {
      return false;
    }
  
    audits.computeIfPresent(id, (key, audit) -> {
      if (audit.status() == AuditStatus.CLOSED) {
        throw new AuditClosedException(id);
      }

      return null;
    });

    return true;
  }

  public Optional<Audit> rename(UUID id, String name) {
    return Optional.ofNullable(audits.computeIfPresent(id, (key, audit) -> {
      if (audit.status() == AuditStatus.CLOSED) {
        throw new AuditClosedException(id);
      }
      return audit.withName(name);
    }));
  }

  public Optional<Audit> changeStatus(UUID id, AuditStatus next) {
    return Optional.ofNullable(audits.computeIfPresent(id, (key, audit) -> {
      if (!audit.status().canMoveTo(next)) {
        throw new InvalidStatusChangeException(audit.status(), next);
      }
      return audit.withStatus(next);
    }));
  }
}
