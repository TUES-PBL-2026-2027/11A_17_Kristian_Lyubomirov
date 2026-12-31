package com.lynk.backend.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateActivityRequest(
        UUID creatorId,
        UUID eventId,
        @NotBlank @Size(max = 120) String title,
        @NotBlank String description,
        @NotBlank @Size(max = 50) String category,
        @NotBlank @Size(max = 120) String locationName,
        @NotNull OffsetDateTime startTime,
        @Min(2) @Max(200)
        int maxParticipants,
        @jakarta.validation.constraints.Pattern(regexp = "PUBLIC|FRIENDS_ONLY|PRIVATE") String visibility,
        Boolean requiresApproval
) {
    public CreateActivityRequest(UUID creatorId, UUID eventId, String title, String description, String category,
                                 String locationName, OffsetDateTime startTime, int maxParticipants) {
        this(creatorId, eventId, title, description, category, locationName, startTime, maxParticipants, null, null);
    }
}
