package com.lynk.backend.dto;
import com.lynk.backend.model.FriendshipStatus;
import jakarta.validation.constraints.NotNull;
public record FriendshipDecision(@NotNull FriendshipStatus status) {}
