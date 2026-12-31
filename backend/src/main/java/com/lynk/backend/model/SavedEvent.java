package com.lynk.backend.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "saved_events") @IdClass(SavedEventId.class)
public class SavedEvent {
    @Id @Column(name = "user_id", nullable = false) private UUID userId;
    @Id @Column(name = "event_id", nullable = false) private UUID eventId;
    @Column(name = "saved_at", nullable = false, updatable = false) private OffsetDateTime savedAt = OffsetDateTime.now();
    protected SavedEvent() {}
    public SavedEvent(UUID userId, UUID eventId) { this.userId = userId; this.eventId = eventId; }
    public UUID getUserId() { return userId; }
    public UUID getEventId() { return eventId; }
}
