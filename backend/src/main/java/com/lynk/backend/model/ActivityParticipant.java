package com.lynk.backend.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "activity_participants", uniqueConstraints = @UniqueConstraint(name = "uq_activity_user", columnNames = {"activity_id", "user_id"}))
public class ActivityParticipant {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(name = "activity_id", nullable = false)
    private UUID activityId;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private ParticipantStatus status = ParticipantStatus.JOINED;
    @Column(name = "joined_at", nullable = false, updatable = false)
    private OffsetDateTime joinedAt = OffsetDateTime.now();

    protected ActivityParticipant() {}
    public ActivityParticipant(UUID activityId, UUID userId, ParticipantStatus status) {
        this.activityId = activityId; this.userId = userId; this.status = status;
    }
    public UUID getId() { return id; }
    public UUID getActivityId() { return activityId; }
    public UUID getUserId() { return userId; }
    public ParticipantStatus getStatus() { return status; }
    public OffsetDateTime getJoinedAt() { return joinedAt; }
    public void setStatus(ParticipantStatus status) { this.status = status; }
}
