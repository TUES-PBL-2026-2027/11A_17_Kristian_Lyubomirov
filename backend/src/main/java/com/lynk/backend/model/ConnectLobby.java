package com.lynk.backend.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "connect_lobbies")
public class ConnectLobby {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "activity_id", nullable = false, unique = true) private UUID activityId;
    @Column(name = "is_active", nullable = false) private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    protected ConnectLobby() {}
    public ConnectLobby(UUID activityId) { this.activityId = activityId; }
    public UUID getId() { return id; }
    public UUID getActivityId() { return activityId; }
    public boolean isActive() { return active; }
}
