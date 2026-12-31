package com.lynk.backend.dto;
import java.util.List;
import java.util.UUID;
public record UserProfileResponse(UUID id, String username, boolean anonymized,
                                  String displayName, String bio, String avatarUrl, String cityArea,
                                  String visibility, String themePreference, boolean locationAllowed,
                                  List<InterestResponse> interests) {}
