package com.lynk.backend.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "lobby_messages")
public class LobbyMessage {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "lobby_id", nullable = false) private UUID lobbyId;
    @Column(name = "sender_id", nullable = false) private UUID senderId;
    @Column(nullable = false, columnDefinition = "TEXT") private String content;
    @Column(name = "is_deleted", nullable = false) private boolean deleted = false;
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    protected LobbyMessage() {}
    public LobbyMessage(UUID lobbyId, UUID senderId, String content) { this.lobbyId = lobbyId; this.senderId = senderId; this.content = content; }
    public UUID getId() { return id; }
    public UUID getLobbyId() { return lobbyId; }
    public UUID getSenderId() { return senderId; }
    public String getContent() { return content; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
