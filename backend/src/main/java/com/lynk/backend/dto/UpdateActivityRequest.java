package com.lynk.backend.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;

public record UpdateActivityRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank String description,
        @NotBlank @Size(max = 50) String category,
        @NotBlank @Size(max = 120) String locationName,
        @NotNull OffsetDateTime startTime,
        @Min(2) @Max(200) int maxParticipants,
        @Pattern(regexp = "PUBLIC|FRIENDS_ONLY|PRIVATE") String visibility,
        Boolean requiresApproval
) {
    public UpdateActivityRequest(String title, String description, String category, String locationName,
                                 OffsetDateTime startTime, int maxParticipants) {
        this(title, description, category, locationName, startTime, maxParticipants, null, null);
    }
}
