package com.lynk.backend.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateActivityRequest(
        UUID creatorId,
        UUID eventId,
        String title,
        String description,
        String category,
        String locationName,
        OffsetDateTime startTime,
        int maxParticipants
) {}