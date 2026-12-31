package com.lynk.backend.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "friendships", uniqueConstraints = @UniqueConstraint(name = "uq_friendship_pair", columnNames = {"requester_id", "receiver_id"}))
public class Friendship {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "requester_id", nullable = false) private UUID requesterId;
    @Column(name = "receiver_id", nullable = false) private UUID receiverId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private FriendshipStatus status = FriendshipStatus.PENDING;
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    protected Friendship() {}
    public Friendship(UUID requesterId, UUID receiverId) { this.requesterId = requesterId; this.receiverId = receiverId; }
    public UUID getId() { return id; }
    public UUID getRequesterId() { return requesterId; }
    public UUID getReceiverId() { return receiverId; }
    public FriendshipStatus getStatus() { return status; }
    public void setStatus(FriendshipStatus status) { this.status = status; }
}
