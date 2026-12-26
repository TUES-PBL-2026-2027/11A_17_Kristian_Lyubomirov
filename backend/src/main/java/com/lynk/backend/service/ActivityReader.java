package com.lynk.backend.service;

import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityStatus;

import java.util.List;
import java.util.UUID;

public interface ActivityReader {
    List<Activity> findAll();
    Activity findById(UUID id);
    List<Activity> findByStatus(ActivityStatus status);
    List<Activity> findByCategory(String category);
}