package com.lynk.backend;

import com.lynk.backend.dto.CreateActivityRequest;
import com.lynk.backend.dto.UpdateActivityRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.Activity;
import com.lynk.backend.model.ActivityParticipant;
import com.lynk.backend.model.ActivityStatus;
import com.lynk.backend.model.ParticipantStatus;
import com.lynk.backend.repository.*;
import com.lynk.backend.service.ActivityService;
import com.lynk.backend.service.AuthTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ActivityServiceTest {
    private ActivityRepository activities;
    private ActivityParticipantRepository participants;
    private UserRepository users;
    private ActivityService service;

    @BeforeEach void setUp() {
        activities = mock(ActivityRepository.class);
        participants = mock(ActivityParticipantRepository.class);
        users = mock(UserRepository.class);
        service = new ActivityService(activities, participants, users, mock(EventRepository.class), mock(ConnectLobbyRepository.class),
                mock(FriendshipRepository.class), mock(UserBlockRepository.class));
    }

    @Test void joinOfLastAvailablePlaceMarksActivityFull() {
        UUID activityId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Activity activity = mock(Activity.class);
        when(activities.findLockedById(activityId)).thenReturn(Optional.of(activity));
        when(users.existsById(userId)).thenReturn(true);
        when(activity.getStatus()).thenReturn(ActivityStatus.OPEN);
        when(activity.isRequiresApproval()).thenReturn(false);
        when(activity.getMaxParticipants()).thenReturn(2);
        when(participants.findByActivityIdAndUserId(activityId, userId)).thenReturn(Optional.empty());
        when(participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED)).thenReturn(1L);
        when(participants.save(any(ActivityParticipant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ActivityParticipant joined = service.join(activityId, userId);

        assertEquals(ParticipantStatus.JOINED, joined.getStatus());
        verify(activity).markAsFull();
    }

    @Test void fullActivityRejectsAnotherJoin() {
        UUID activityId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Activity activity = mock(Activity.class);
        when(activities.findLockedById(activityId)).thenReturn(Optional.of(activity));
        when(users.existsById(userId)).thenReturn(true);
        when(activity.getStatus()).thenReturn(ActivityStatus.FULL);
        when(activity.isRequiresApproval()).thenReturn(false);
        when(activity.getMaxParticipants()).thenReturn(2);
        when(participants.findByActivityIdAndUserId(activityId, userId)).thenReturn(Optional.empty());
        when(participants.countByActivityIdAndStatus(activityId, ParticipantStatus.JOINED)).thenReturn(2L);

        DomainException error = assertThrows(DomainException.class, () -> service.join(activityId, userId));

        assertEquals(409, error.getStatus().value());
        verify(participants, never()).save(any());
    }

    @Test void nonOwnerCannotUpdateActivity() {
        UUID activityId = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();
        Activity activity = mock(Activity.class);
        when(activities.findLockedById(activityId)).thenReturn(Optional.of(activity));
        when(activity.getCreatorId()).thenReturn(creatorId);
        UpdateActivityRequest request = new UpdateActivityRequest("Занимание", "Описание", "Спорт", "София",
                OffsetDateTime.now().plusDays(1), 10);

        DomainException error = assertThrows(DomainException.class, () -> service.update(activityId, UUID.randomUUID(), request));

        assertEquals(403, error.getStatus().value());
        verify(activity, never()).update(any(), any(), any(), any(), any(), anyInt(), any(), any());
    }

    @Test void activityCapacityMatchesDatabaseRange() {
        UUID creatorId = UUID.randomUUID();
        CreateActivityRequest request = new CreateActivityRequest(creatorId, null, "Колоездене", "Текст", "Спорт", "София",
                OffsetDateTime.now().plusDays(1), 201);

        DomainException error = assertThrows(DomainException.class, () -> service.create(request));

        assertEquals(400, error.getStatus().value());
        verifyNoInteractions(users);
    }

    @Test void bearerTokensAreSignedAndRejectTampering() {
        AuthTokenService tokens = new AuthTokenService("local-test-key-that-is-at-least-32-bytes-long");
        UUID userId = UUID.randomUUID();
        String token = tokens.issue(userId);

        assertEquals(userId, tokens.verify(token));
        assertThrows(DomainException.class, () -> tokens.verify(token + "x"));
    }
}
