package com.lynk.backend.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
@Entity @Table(name = "events", uniqueConstraints = @UniqueConstraint(name = "uq_events_source_external", columnNames = {"source_name", "external_id"}))
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, length = 150) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Column(nullable = false, length = 50) private String category;
    @Column(name = "location_name", nullable = false, length = 150) private String locationName;
    @Column(length = 100) private String district;
    @Column(name = "start_time", nullable = false) private OffsetDateTime startTime;
    @Column(name = "end_time") private OffsetDateTime endTime;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal price = BigDecimal.ZERO;
    @Column(name = "source_name", length = 80) private String sourceName;
    @Column(name = "external_id", length = 120) private String externalId;
    @Column(nullable = false, length = 20) private String status = "UPCOMING";
    protected Event() {}
    public Event(String title, String description, String category, String locationName, String district, OffsetDateTime startTime, OffsetDateTime endTime, BigDecimal price) {
        this.title = title; this.description = description; this.category = category; this.locationName = locationName;
        this.district = district; this.startTime = startTime; this.endTime = endTime; this.price = price == null ? BigDecimal.ZERO : price;
    }
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getLocationName() { return locationName; }
    public String getDistrict() { return district; }
    public OffsetDateTime getStartTime() { return startTime; }
    public OffsetDateTime getEndTime() { return endTime; }
    public BigDecimal getPrice() { return price; }
    public String getStatus() { return status; }
}
