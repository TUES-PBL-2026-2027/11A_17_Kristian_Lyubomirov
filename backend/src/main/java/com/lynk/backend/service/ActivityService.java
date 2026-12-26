package com.lynk.backend.service;

import com.lynk.backend.dto.CreateActivityRequest;
import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityStatus;
import com.lynk.backend.repository.ActivityRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ActivityService implements ActivityReader, ActivityCreator {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    @Override
    public List<Activity> findAll() {
        return activityRepository.findAll();
    }

    @Override
    public Activity findById(UUID id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Activity not found: " + id));
    }

    @Override
    public List<Activity> findByStatus(ActivityStatus status) {
        return activityRepository.findByStatus(status);
    }

    @Override
    public List<Activity> findByCategory(String category) {
        return activityRepository.findByCategoryIgnoreCase(category);
    }

    @Override
    public Activity create(CreateActivityRequest request) {
        if (request == null || request.creatorId() == null) {
            throw new IllegalArgumentException("creatorId is required");
        }
        if (request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("title is required");
        }
        if (request.category() == null || request.category().isBlank()) {
            throw new IllegalArgumentException("category is required");
        }
        if (request.locationName() == null || request.locationName().isBlank()) {
            throw new IllegalArgumentException("locationName is required");
        }
        if (request.startTime() == null) {
            throw new IllegalArgumentException("startTime is required");
        }

        Activity activity = new Activity(
                request.creatorId(),
                request.eventId(),
                request.title().trim(),
                request.description(),
                request.category().trim(),
                request.locationName().trim(),
                request.startTime(),
                request.maxParticipants()
        );
        return activityRepository.save(activity);
    }
}