package com.lynk.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "profiles")
public class Profile {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "user_id", nullable = false, unique = true) private UUID userId;
    @Column(name = "display_name", nullable = false, length = 100) private String displayName;
    @Column(columnDefinition = "TEXT") private String bio;
    @Column(name = "avatar_url", columnDefinition = "TEXT") private String avatarUrl;
    @Column(name = "city_area", length = 100) private String cityArea;
    @Column(nullable = false, length = 20) private String visibility = "PUBLIC";
    @Column(name = "theme_preference", nullable = false, length = 20) private String themePreference = "DARK";
    @Column(name = "location_allowed", nullable = false) private boolean locationAllowed = false;
    protected Profile() {}
    public Profile(UUID userId, String displayName) { this.userId = userId; this.displayName = displayName; }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getDisplayName() { return displayName; }
    public String getBio() { return bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getCityArea() { return cityArea; }
    public String getVisibility() { return visibility; }
    public String getThemePreference() { return themePreference; }
    public boolean isLocationAllowed() { return locationAllowed; }
    public void update(String displayName, String bio, String avatarUrl, String cityArea, String visibility, String themePreference, Boolean locationAllowed) {
        this.displayName = displayName; this.bio = bio; this.avatarUrl = avatarUrl; this.cityArea = cityArea;
        if (visibility != null) this.visibility = visibility;
        if (themePreference != null) this.themePreference = themePreference;
        if (locationAllowed != null) this.locationAllowed = locationAllowed;
    }
}
