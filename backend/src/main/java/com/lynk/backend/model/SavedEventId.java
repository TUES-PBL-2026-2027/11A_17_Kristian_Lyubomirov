package com.lynk.backend.model;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
public class SavedEventId implements Serializable {
    public UUID userId;
    public UUID eventId;
    public SavedEventId() {}
    public SavedEventId(UUID userId, UUID eventId) { this.userId = userId; this.eventId = eventId; }
    @Override public boolean equals(Object other) { return other instanceof SavedEventId that && Objects.equals(userId, that.userId) && Objects.equals(eventId, that.eventId); }
    @Override public int hashCode() { return Objects.hash(userId, eventId); }
}
