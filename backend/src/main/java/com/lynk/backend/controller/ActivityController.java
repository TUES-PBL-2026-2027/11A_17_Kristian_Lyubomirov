package com.lynk.backend.controller;
import com.lynk.backend.dto.CreateActivityRequest;
import com.lynk.backend.dto.CreateMessageRequest;
import com.lynk.backend.dto.UpdateActivityRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityParticipant;
import com.lynk.backend.model.ActivityStatus;
import com.lynk.backend.model.LobbyMessage;
import com.lynk.backend.service.ActivityCreator;
import com.lynk.backend.service.ActivityReader;
import com.lynk.backend.service.ActivityService;
import com.lynk.backend.service.AuthContext;
import com.lynk.backend.service.LobbyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController @RequestMapping("/api/activities")
public class ActivityController {
    private final ActivityReader reader;
    private final ActivityCreator creator;
    private final ActivityService activities;
    private final AuthContext auth;
    private final LobbyService lobbies;
    public ActivityController(ActivityReader reader, ActivityCreator creator, ActivityService activities, AuthContext auth, LobbyService lobbies) {
        this.reader = reader; this.creator = creator; this.activities = activities; this.auth = auth; this.lobbies = lobbies;
    }
    @GetMapping public List<Activity> getActivities(@RequestParam(required = false) ActivityStatus status, @RequestParam(required = false) String category, HttpServletRequest request) {
        UUID viewer = auth.optionalUser(request);
        List<Activity> found;
        if (status != null) found = reader.findByStatus(status);
        else if (category != null && !category.isBlank()) found = reader.findByCategory(category);
        else found = reader.findAll();
        return found.stream().filter(activity -> activities.canView(activity, viewer)).toList();
    }
    @GetMapping("/{id}") public Activity getActivity(@PathVariable UUID id, HttpServletRequest request) { return activities.findVisibleById(id, auth.optionalUser(request)); }
    @PostMapping public ResponseEntity<Activity> createActivity(@Valid @RequestBody CreateActivityRequest request, HttpServletRequest servletRequest) {
        UUID actor = auth.requireUser(servletRequest);
        if (request.creatorId() != null && !request.creatorId().equals(actor)) throw DomainException.forbidden("creatorId must match the authenticated user");
        CreateActivityRequest trusted = new CreateActivityRequest(actor, request.eventId(), request.title(), request.description(), request.category(), request.locationName(), request.startTime(), request.maxParticipants());
        return ResponseEntity.status(HttpStatus.CREATED).body(creator.create(trusted));
    }
    @PutMapping("/{id}") public Activity update(@PathVariable UUID id, @Valid @RequestBody UpdateActivityRequest request, HttpServletRequest servletRequest) {
        return activities.update(id, auth.requireUser(servletRequest), request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable UUID id, HttpServletRequest servletRequest) {
        activities.delete(id, auth.requireUser(servletRequest)); return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/join") public ActivityParticipant join(@PathVariable UUID id, HttpServletRequest servletRequest) {
        return activities.join(id, auth.requireUser(servletRequest));
    }
    @DeleteMapping("/{id}/leave") public ResponseEntity<Void> leave(@PathVariable UUID id, HttpServletRequest servletRequest) {
        activities.leave(id, auth.requireUser(servletRequest)); return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/participants/{userId}/invite") public ActivityParticipant invite(@PathVariable UUID id, @PathVariable UUID userId, HttpServletRequest servletRequest) {
        return activities.invite(id, auth.requireUser(servletRequest), userId);
    }
    @PostMapping("/{id}/participants/{userId}/approve") public ActivityParticipant approve(@PathVariable UUID id, @PathVariable UUID userId, HttpServletRequest servletRequest) {
        return activities.approve(id, auth.requireUser(servletRequest), userId);
    }
    @DeleteMapping("/{id}/participants/{userId}/request") public ResponseEntity<Void> rejectRequest(@PathVariable UUID id, @PathVariable UUID userId, HttpServletRequest servletRequest) {
        activities.rejectRequest(id, auth.requireUser(servletRequest), userId); return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/{id}/participants/{userId}") public ResponseEntity<Void> removeParticipant(@PathVariable UUID id, @PathVariable UUID userId, HttpServletRequest servletRequest) {
        activities.removeParticipant(id, auth.requireUser(servletRequest), userId); return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/messages") public List<LobbyMessage> messages(@PathVariable UUID id, HttpServletRequest servletRequest) {
        return lobbies.list(id, auth.requireUser(servletRequest));
    }
    @PostMapping("/{id}/messages") public ResponseEntity<LobbyMessage> sendMessage(@PathVariable UUID id, @Valid @RequestBody CreateMessageRequest request, HttpServletRequest servletRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lobbies.send(id, auth.requireUser(servletRequest), request));
    }
}
