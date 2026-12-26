package com.lynk.backend.repository;

import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ActivityRepository extends JpaRepository<Activity, UUID> {
    List<Activity> findByStatus(ActivityStatus status);
    List<Activity> findByCategoryIgnoreCase(String category);
}
