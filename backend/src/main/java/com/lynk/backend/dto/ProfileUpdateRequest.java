package com.lynk.backend.dto;
import jakarta.validation.constraints.*;
public record ProfileUpdateRequest(@NotBlank @Size(max = 100) String displayName,
                                   String bio, String avatarUrl, @Size(max = 100) String cityArea,
                                   @Pattern(regexp = "PUBLIC|FRIENDS_ONLY|PRIVATE") String visibility,
                                   @Pattern(regexp = "DARK|LIGHT|SYSTEM") String themePreference,
                                   Boolean locationAllowed) {}
