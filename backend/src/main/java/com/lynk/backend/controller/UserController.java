package com.lynk.backend.controller;
import com.lynk.backend.dto.*;
import com.lynk.backend.model.Activity;
import com.lynk.backend.model.Event;
import com.lynk.backend.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController @RequestMapping("/api")
public class UserController {
    private final UserService users;
    private final AuthContext auth;
    private final RecommendationStrategy recommendations;
    private final ActivityService activities;
    private final EventService events;
    public UserController(UserService users, AuthContext auth, RecommendationStrategy recommendations, ActivityService activities, EventService events) {
        this.users = users; this.auth = auth; this.recommendations = recommendations; this.activities = activities; this.events = events;
    }
    @GetMapping("/users/{id}") public UserProfileResponse getUser(@PathVariable UUID id, HttpServletRequest request) { return users.get(id, auth.requireUser(request)); }
    @PutMapping("/users/{id}") public UserProfileResponse updateUser(@PathVariable UUID id, @Valid @RequestBody ProfileUpdateRequest body, HttpServletRequest request) { return users.update(id, auth.requireUser(request), body); }
    @GetMapping("/users/search") public List<UserProfileResponse> search(@RequestParam String q, HttpServletRequest request) { return users.search(q, auth.requireUser(request)); }
    @GetMapping("/interests") public List<InterestResponse> interests() { return users.listInterests(); }
    @GetMapping("/users/{id}/interests") public List<InterestResponse> userInterests(@PathVariable UUID id, HttpServletRequest request) { return users.getInterests(id, auth.requireUser(request)); }
    @PutMapping("/users/{id}/interests") public List<InterestResponse> setInterests(@PathVariable UUID id, @Valid @RequestBody InterestAssignmentRequest body, HttpServletRequest request) { return users.assignInterests(id, auth.requireUser(request), body.interestIds()); }
    @GetMapping("/users/{id}/recommendations") public List<Event> recommendations(@PathVariable UUID id, HttpServletRequest request) {
        if (!id.equals(auth.requireUser(request))) throw com.lynk.backend.exception.DomainException.forbidden("Recommendations are private to the account owner");
        return recommendations.recommend(id);
    }
    @GetMapping("/users/{id}/saved-events") public List<Event> savedEvents(@PathVariable UUID id, HttpServletRequest request) {
        if (!id.equals(auth.requireUser(request))) throw com.lynk.backend.exception.DomainException.forbidden("Saved events are private to the account owner");
        return events.saved(id);
    }
    @GetMapping("/users/{id}/activities/upcoming") public List<Activity> upcoming(@PathVariable UUID id, HttpServletRequest request) {
        if (!id.equals(auth.requireUser(request))) throw com.lynk.backend.exception.DomainException.forbidden("Calendar is private to the account owner");
        return activities.upcoming(id);
    }
    @GetMapping("/users/{id}/activities/history") public List<Activity> history(@PathVariable UUID id, HttpServletRequest request) {
        if (!id.equals(auth.requireUser(request))) throw com.lynk.backend.exception.DomainException.forbidden("Activity history is private to the account owner");
        return activities.history(id);
    }
}
