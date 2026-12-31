package com.lynk.backend.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;
public record CreateReportRequest(@NotBlank @Pattern(regexp = "USER|ACTIVITY|EVENT|MESSAGE") String targetType,
                                  @NotNull UUID targetId, @NotBlank @Size(max = 4000) String reason) {}
