package com.lynk.backend.repository;

import com.lynk.backend.model.ActivityParticipant;
import com.lynk.backend.model.ParticipantStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActivityParticipantRepository extends JpaRepository<ActivityParticipant, UUID> {
    long countByActivityIdAndStatus(UUID activityId, ParticipantStatus status);
    Optional<ActivityParticipant> findByActivityIdAndUserId(UUID activityId, UUID userId);
    boolean existsByActivityIdAndUserIdAndStatus(UUID activityId, UUID userId, ParticipantStatus status);
    List<ActivityParticipant> findByUserIdAndStatus(UUID userId, ParticipantStatus status);
}
