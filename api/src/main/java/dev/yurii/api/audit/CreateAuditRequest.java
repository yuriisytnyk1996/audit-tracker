package dev.yurii.api.audit;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAuditRequest(
  @NotBlank @Size(max = 100) String name
) {}
