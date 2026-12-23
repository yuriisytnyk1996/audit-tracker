package dev.yurii.api.audit;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull AuditStatus status) {}
