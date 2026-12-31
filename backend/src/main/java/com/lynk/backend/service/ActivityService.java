package com.lynk.backend.service;

import com.lynk.backend.dto.CreateActivityRequest;
import com.lynk.backend.dto.UpdateActivityRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.*;
import com.lynk.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ActivityService implements ActivityReader, ActivityCreator {
    private final ActivityRepository activities;
    private final ActivityParticipantRepository participants;
    private final UserRepository users;
    private final EventRepository events;
    private final ConnectLobbyRepository lobbies;
    private final FriendshipRepository friendships;
    private final UserBlockRepository blocks;

    public ActivityService(ActivityRepository activities, ActivityParticipantRepository participants, UserRepository users,
                           EventRepository events, ConnectLobbyRepository lobbies, FriendshipRepository friendships, UserBlockRepository blocks) {
        this.activities = activities; this.participants = participants; this.users = users; this.events = events; this.lobbies = lobbies;
        this.friendships = friendships; this.blocks = blocks;
    }
    @Override @Transactional(readOnly = true)
    public List<Activity> findAll() { return activities.findAll(); }
    @Override @Transactional(readOnly = true)
    public Activity findById(UUID id) { return activities.findById(id).orElseThrow(() -> DomainException.notFound("Activity not found")); }
    @Override @Transactional(readOnly = true)
    public List<Activity> findByStatus(ActivityStatus status) { return activities.findByStatus(status); }
    @Override @Transactional(readOnly = true)
    public List<Activity> findByCategory(String category) { return activities.findByCategoryIgnoreCase(category); }
    @Transactional(readOnly = true)
    public List<Activity> findVisible(UUID viewerId) { return activities.findAll().stream().filter(activity -> canView(activity, viewerId)).toList(); }
    @Transactional(readOnly = true)
    public Activity findVisibleById(UUID activityId, UUID viewerId) {
        Activity activity = findById(activityId);
        if (!canView(activity, viewerId)) throw DomainException.notFound("Activity not found");
        return activity;
    }
    public boolean canView(Activity activity, UUID viewerId) {
        if (viewerId != null && (blocks.existsByBlockerIdAndBlockedId(viewerId, activity.getCreatorId())
                || blocks.existsByBlockerIdAndBlockedId(activity.getCreatorId(), viewerId))) return false;
        if ("PUBLIC".equals(activity.getVisibility())) return true;
        if (viewerId == null) return false;
        if (activity.getCreatorId().equals(viewerId) || isJoined(activity.getId(), viewerId)
                || participants.existsByActivityIdAndUserIdAndStatus(activity.getId(), viewerId, ParticipantStatus.INVITED)) return true;
        return "FRIENDS_ONLY".equals(activity.getVisibility()) && friendships.findForUser(activity.getCreatorId(), FriendshipStatus.ACCEPTED).stream()
                .anyMatch(friendship -> friendship.getRequesterId().equals(viewerId) || friendship.getReceiverId().equals(viewerId));
    }

    @Override @Transactional
    public Activity create(CreateActivityRequest request) {
        if (request == null || request.creatorId() == null) throw DomainException.badRequest("Authenticated creator is required");
        validateActivity(request.title(), request.description(), request.category(), request.locationName(), request.startTime(), request.maxParticipants());
        if (!users.existsById(request.creatorId())) throw DomainException.notFound("Creator user not found");
        if (request.eventId() != null && !events.existsById(request.eventId())) throw DomainException.notFound("Linked event not found");
        Activity activity = new Activity(request.creatorId(), request.eventId(), request.title().trim(), request.description(),
                request.category().trim(), request.locationName().trim(), request.startTime(), request.maxParticipants());
        activity.configure(request.visibility(), request.requiresApproval());
        activity = activities.save(activity);
        participants.save(new ActivityParticipant(activity.getId(), request.creatorId(), ParticipantStatus.JOINED));
        lobbies.save(new ConnectLobby(activity.getId()));
        return activity;
    }
    @Transactional
    public Activity update(UUID activityId, UUID actorId, UpdateActivityRequest request) {
        Activity activity = locked(activityId);
        requireOwner(activity, actorId);
        validateActivity(request.title(), request.description(), request.category(), request.locationName(), request.startTime(), request.maxParticipants());
        long joined = participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED);
        activity.update(request.title().trim(), request.description(), request.category().trim(), request.locationName().trim(), request.startTime(), request.maxParticipants(), request.visibility(), request.requiresApproval());
        if (activity.getStatus() == ActivityStatus.OPEN || activity.getStatus() == ActivityStatus.FULL) {
            if (joined >= request.maxParticipants()) activity.markAsFull(); else activity.reopenIfSpaceAvailable();
        }
        return activity;
    }
    @Transactional
    public void delete(UUID activityId, UUID actorId) {
        Activity activity = locked(activityId);
        requireOwner(activity, actorId);
        activities.delete(activity);
    }
    @Transactional
    public ActivityParticipant join(UUID activityId, UUID userId) {
        Activity activity = locked(activityId);
        if (!users.existsById(userId)) throw DomainException.notFound("User not found");
        if (activity.getStatus() == ActivityStatus.CANCELLED || activity.getStatus() == ActivityStatus.COMPLETED) throw DomainException.conflict("This activity is closed");
        ActivityParticipant participant = participants.findByActivityIdAndUserId(activityId, userId).orElse(null);
        if (participant != null && participant.getStatus() == ParticipantStatus.JOINED) throw DomainException.conflict("You already joined this activity");
        if (participant != null && participant.getStatus() == ParticipantStatus.PENDING) throw DomainException.conflict("Your join request is already pending");
        if (participant != null && participant.getStatus() == ParticipantStatus.REMOVED) throw DomainException.forbidden("You were removed from this activity");
        boolean approval = activity.isRequiresApproval();
        long joined = participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED);
        if (activity.getStatus() == ActivityStatus.FULL && joined < activity.getMaxParticipants()) activity.reopenIfSpaceAvailable();
        if (!approval && joined >= activity.getMaxParticipants()) {
            activity.markAsFull();
            throw DomainException.conflict("This activity has reached capacity");
        }
        ParticipantStatus next = approval ? ParticipantStatus.PENDING : ParticipantStatus.JOINED;
        if (participant == null) participant = participants.save(new ActivityParticipant(activityId, userId, next));
        else participant.setStatus(next);
        if (!approval && joined + 1 >= activity.getMaxParticipants()) activity.markAsFull();
        return participant;
    }
    @Transactional
    public ActivityParticipant invite(UUID activityId, UUID actorId, UUID userId) {
        Activity activity = locked(activityId);
        requireOwner(activity, actorId);
        if (!users.existsById(userId)) throw DomainException.notFound("User not found");
        if (activity.getStatus() == ActivityStatus.CANCELLED || activity.getStatus() == ActivityStatus.COMPLETED) throw DomainException.conflict("This activity is closed");
        ActivityParticipant participant = participants.findByActivityIdAndUserId(activityId, userId).orElse(null);
        if (participant != null && participant.getStatus() == ParticipantStatus.REMOVED) throw DomainException.forbidden("This user was removed from the activity");
        if (participant != null && (participant.getStatus() == ParticipantStatus.JOINED || participant.getStatus() == ParticipantStatus.PENDING || participant.getStatus() == ParticipantStatus.INVITED)) {
            throw DomainException.conflict("This user already has an active membership or invitation");
        }
        if (participant == null) return participants.save(new ActivityParticipant(activityId, userId, ParticipantStatus.INVITED));
        participant.setStatus(ParticipantStatus.INVITED);
        return participant;
    }
    @Transactional
    public ActivityParticipant approve(UUID activityId, UUID actorId, UUID userId) {
        Activity activity = locked(activityId);
        requireOwner(activity, actorId);
        if (activity.getStatus() == ActivityStatus.CANCELLED || activity.getStatus() == ActivityStatus.COMPLETED) throw DomainException.conflict("This activity is closed");
        ActivityParticipant participant = participants.findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> DomainException.notFound("Join request not found"));
        if (participant.getStatus() != ParticipantStatus.PENDING) throw DomainException.conflict("There is no pending join request for this user");
        long joined = participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED);
        if (activity.getStatus() == ActivityStatus.FULL && joined < activity.getMaxParticipants()) activity.reopenIfSpaceAvailable();
        if (joined >= activity.getMaxParticipants()) throw DomainException.conflict("This activity has reached capacity");
        participant.setStatus(ParticipantStatus.JOINED);
        if (joined + 1 >= activity.getMaxParticipants()) activity.markAsFull();
        return participant;
    }
    @Transactional
    public void rejectRequest(UUID activityId, UUID actorId, UUID userId) {
        Activity activity = locked(activityId);
        requireOwner(activity, actorId);
        ActivityParticipant participant = participants.findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> DomainException.notFound("Join request not found"));
        if (participant.getStatus() != ParticipantStatus.PENDING) throw DomainException.conflict("There is no pending join request for this user");
        participant.setStatus(ParticipantStatus.LEFT);
    }
    @Transactional
    public void removeParticipant(UUID activityId, UUID actorId, UUID userId) {
        Activity activity = locked(activityId);
        requireOwner(activity, actorId);
        if (activity.getCreatorId().equals(userId)) throw DomainException.conflict("The creator cannot be removed from their own activity");
        ActivityParticipant participant = participants.findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> DomainException.notFound("Activity participant not found"));
        if (participant.getStatus() == ParticipantStatus.REMOVED) return;
        participant.setStatus(ParticipantStatus.REMOVED);
        if (activity.getStatus() == ActivityStatus.FULL && participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED) < activity.getMaxParticipants()) {
            activity.reopenIfSpaceAvailable();
        }
    }
    @Transactional
    public void leave(UUID activityId, UUID userId) {
        Activity activity = locked(activityId);
        if (activity.getCreatorId().equals(userId)) throw DomainException.conflict("The creator cannot leave their own activity");
        ActivityParticipant participant = participants.findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> DomainException.conflict("You are not a participant"));
        if (participant.getStatus() != ParticipantStatus.JOINED && participant.getStatus() != ParticipantStatus.PENDING && participant.getStatus() != ParticipantStatus.INVITED) {
            throw DomainException.conflict("You are not an active participant");
        }
        participant.setStatus(ParticipantStatus.LEFT);
        if (activity.getStatus() == ActivityStatus.FULL && participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED) < activity.getMaxParticipants()) {
            activity.reopenIfSpaceAvailable();
        }
    }
    @Transactional(readOnly = true)
    public List<Activity> upcoming(UUID userId) { return activities.findUpcomingForUser(userId, java.time.OffsetDateTime.now(), ParticipantStatus.JOINED, ActivityStatus.CANCELLED); }
    @Transactional(readOnly = true)
    public List<Activity> history(UUID userId) { return activities.findHistoryForUser(userId, java.time.OffsetDateTime.now(), ParticipantStatus.JOINED, ActivityStatus.COMPLETED); }
    public boolean isJoined(UUID activityId, UUID userId) { return participants.existsByActivityIdAndUserIdAndStatus(activityId, userId, ParticipantStatus.JOINED); }
    public UUID getLobbyId(UUID activityId) {
        return lobbies.findByActivityId(activityId).orElseThrow(() -> DomainException.notFound("Connect lobby not found")).getId();
    }
    private Activity locked(UUID id) { return activities.findLockedById(id).orElseThrow(() -> DomainException.notFound("Activity not found")); }
    private void requireOwner(Activity activity, UUID actorId) { if (!activity.getCreatorId().equals(actorId)) throw DomainException.forbidden("Only the activity creator can change it"); }
    private void validateActivity(String title, String description, String category, String location, java.time.OffsetDateTime start, int max) {
        if (title == null || title.isBlank() || title.length() > 120) throw DomainException.badRequest("title is required and must be at most 120 characters");
        if (description == null) throw DomainException.badRequest("description is required");
        if (category == null || category.isBlank() || category.length() > 50) throw DomainException.badRequest("category is required and must be at most 50 characters");
        if (location == null || location.isBlank() || location.length() > 120) throw DomainException.badRequest("locationName is required and must be at most 120 characters");
        if (start == null) throw DomainException.badRequest("startTime is required");
        if (max < 2 || max > 200) throw DomainException.badRequest("maxParticipants must be between 2 and 200");
    }
}
