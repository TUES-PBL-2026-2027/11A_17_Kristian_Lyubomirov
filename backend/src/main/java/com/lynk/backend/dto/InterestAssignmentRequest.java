package com.lynk.backend.dto;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
public record InterestAssignmentRequest(@NotNull Set<Integer> interestIds) {}
