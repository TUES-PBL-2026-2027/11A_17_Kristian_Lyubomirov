package com.lynk.backend.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "reports")
public class Report {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "reporter_id", nullable = false) private UUID reporterId;
    @Column(name = "target_type", nullable = false, length = 30) private String targetType;
    @Column(name = "target_id", nullable = false) private UUID targetId;
    @Column(nullable = false, columnDefinition = "TEXT") private String reason;
    @Column(nullable = false, length = 20) private String status = "PENDING";
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    protected Report() {}
    public Report(UUID reporterId, String targetType, UUID targetId, String reason) { this.reporterId = reporterId; this.targetType = targetType; this.targetId = targetId; this.reason = reason; }
    public UUID getId() { return id; }
    public UUID getReporterId() { return reporterId; }
    public String getTargetType() { return targetType; }
    public UUID getTargetId() { return targetId; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
