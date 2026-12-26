package com.lynk.backend.controller;

import com.lynk.backend.dto.CreateActivityRequest;
import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityStatus;
import com.lynk.backend.service.ActivityCreator;
import com.lynk.backend.service.ActivityReader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityReader activityReader;
    private final ActivityCreator activityCreator;

    public ActivityController(ActivityReader activityReader, ActivityCreator activityCreator) {
        this.activityReader = activityReader;
        this.activityCreator = activityCreator;
    }

    @GetMapping
    public List<Activity> getActivities(
            @RequestParam(required = false) ActivityStatus status,
            @RequestParam(required = false) String category
    ) {
        if (status != null) {
            return activityReader.findByStatus(status);
        }
        if (category != null && !category.isBlank()) {
            return activityReader.findByCategory(category);
        }
        return activityReader.findAll();
    }

    @GetMapping("/{id}")
    public Activity getActivity(@PathVariable UUID id) {
        return activityReader.findById(id);
    }

    @PostMapping
    public ResponseEntity<Activity> createActivity(@RequestBody CreateActivityRequest request) {
        Activity created = activityCreator.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}