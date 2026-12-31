package com.lynk.backend.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "creator_id", nullable = false)
    private UUID creatorId;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "location_name", nullable = false, length = 120)
    private String locationName;

    @Column(name = "start_time", nullable = false)
    private OffsetDateTime startTime;

    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    @Column(nullable = false, length = 20)
    private String visibility = "PUBLIC";

    @Column(name = "requires_approval", nullable = false)
    private boolean requiresApproval = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActivityStatus status = ActivityStatus.OPEN;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Activity() {
    }

    public Activity(UUID creatorId, UUID eventId, String title, String description,
                    String category, String locationName, OffsetDateTime startTime, int maxParticipants) {
        if (maxParticipants < 2 || maxParticipants > 200) {
            throw new IllegalArgumentException("maxParticipants must be between 2 and 200");
        }
        this.creatorId = creatorId;
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.locationName = locationName;
        this.startTime = startTime;
        this.maxParticipants = maxParticipants;
        this.visibility = "PUBLIC";
        this.requiresApproval = false;
        this.status = ActivityStatus.OPEN;
        this.createdAt = OffsetDateTime.now();
    }

    public boolean canAcceptNewParticipant(int currentParticipantsCount) {
        return this.status == ActivityStatus.OPEN && currentParticipantsCount < this.maxParticipants;
    }

    public void markAsFull() {
        this.status = ActivityStatus.FULL;
    }

    public void reopenIfSpaceAvailable() {
        if (this.status == ActivityStatus.FULL) {
            this.status = ActivityStatus.OPEN;
        }
    }

    public void update(String title, String description, String category, String locationName,
                       OffsetDateTime startTime, int maxParticipants, String visibility, Boolean requiresApproval) {
        if (maxParticipants < 2 || maxParticipants > 200) {
            throw new IllegalArgumentException("maxParticipants must be between 2 and 200");
        }
        this.title = title;
        this.description = description;
        this.category = category;
        this.locationName = locationName;
        this.startTime = startTime;
        this.maxParticipants = maxParticipants;
        if (visibility != null) this.visibility = visibility;
        if (requiresApproval != null) this.requiresApproval = requiresApproval;
    }

    public void configure(String visibility, Boolean requiresApproval) {
        if (visibility != null) this.visibility = visibility;
        if (requiresApproval != null) this.requiresApproval = requiresApproval;
    }

    public UUID getId() { return id; }
    public UUID getCreatorId() { return creatorId; }
    public UUID getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getLocationName() { return locationName; }
    public OffsetDateTime getStartTime() { return startTime; }
    public int getMaxParticipants() { return maxParticipants; }
    public String getVisibility() { return visibility; }
    public boolean isRequiresApproval() { return requiresApproval; }
    public ActivityStatus getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
