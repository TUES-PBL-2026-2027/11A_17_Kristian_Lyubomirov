package com.lynk.backend.service;
import com.lynk.backend.dto.CreateMessageRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.LobbyMessage;
import com.lynk.backend.repository.LobbyMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
@Service
public class LobbyService {
    private final ActivityService activities;
    private final LobbyMessageRepository messages;
    public LobbyService(ActivityService activities, LobbyMessageRepository messages) { this.activities = activities; this.messages = messages; }
    @Transactional(readOnly = true)
    public List<LobbyMessage> list(UUID activityId, UUID actorId) {
        activities.findById(activityId);
        requireParticipant(activityId, actorId);
        return messages.findByLobbyIdAndDeletedFalseOrderByCreatedAtAsc(activities.getLobbyId(activityId));
    }
    @Transactional
    public LobbyMessage send(UUID activityId, UUID actorId, CreateMessageRequest request) {
        activities.findById(activityId);
        requireParticipant(activityId, actorId);
        return messages.save(new LobbyMessage(activities.getLobbyId(activityId), actorId, request.content().trim()));
    }
    private void requireParticipant(UUID activityId, UUID actorId) {
        if (!activities.isJoined(activityId, actorId)) throw DomainException.forbidden("Only joined participants can access this lobby");
    }
}
