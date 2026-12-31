package com.lynk.backend.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "user_blocks") @IdClass(UserBlockId.class)
public class UserBlock {
    @Id @Column(name = "blocker_id", nullable = false) private UUID blockerId;
    @Id @Column(name = "blocked_id", nullable = false) private UUID blockedId;
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    protected UserBlock() {}
    public UserBlock(UUID blockerId, UUID blockedId) { this.blockerId = blockerId; this.blockedId = blockedId; }
}
