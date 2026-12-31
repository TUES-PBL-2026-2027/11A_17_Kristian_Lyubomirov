package com.lynk.backend.repository;

import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.Optional;

import java.util.List;
import java.util.UUID;

public interface ActivityRepository extends JpaRepository<Activity, UUID> {
    List<Activity> findByStatus(ActivityStatus status);
    List<Activity> findByCategoryIgnoreCase(String category);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Activity a where a.id = :id")
    Optional<Activity> findLockedById(@Param("id") UUID id);

    @Query("select distinct a from Activity a where (a.creatorId = :userId or exists " +
            "(select p.id from ActivityParticipant p where p.activityId = a.id and p.userId = :userId and p.status = :joined)) " +
            "and a.startTime >= :now and a.status <> :cancelled order by a.startTime")
    List<Activity> findUpcomingForUser(@Param("userId") UUID userId, @Param("now") OffsetDateTime now,
                                       @Param("joined") com.lynk.backend.model.ParticipantStatus joined,
                                       @Param("cancelled") ActivityStatus cancelled);

    @Query("select distinct a from Activity a where (a.creatorId = :userId or exists " +
            "(select p.id from ActivityParticipant p where p.activityId = a.id and p.userId = :userId and p.status = :joined)) " +
            "and (a.startTime < :now or a.status = :completed) order by a.startTime desc")
    List<Activity> findHistoryForUser(@Param("userId") UUID userId, @Param("now") OffsetDateTime now,
                                      @Param("joined") com.lynk.backend.model.ParticipantStatus joined,
                                      @Param("completed") ActivityStatus completed);
}
