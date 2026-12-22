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
}
