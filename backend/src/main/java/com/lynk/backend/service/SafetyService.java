package com.lynk.backend.service;
import com.lynk.backend.dto.CreateReportRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.Report;
import com.lynk.backend.model.UserBlock;
import com.lynk.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class SafetyService {
    private final UserBlockRepository blocks;
    private final UserRepository users;
    private final ActivityRepository activities;
    private final EventRepository events;
    private final LobbyMessageRepository messages;
    private final ReportRepository reports;
    public SafetyService(UserBlockRepository blocks, UserRepository users, ActivityRepository activities,
                         EventRepository events, LobbyMessageRepository messages, ReportRepository reports) {
        this.blocks = blocks; this.users = users; this.activities = activities; this.events = events; this.messages = messages; this.reports = reports;
    }
    @Transactional public void block(UUID actorId, UUID targetId) {
        if (actorId.equals(targetId)) throw DomainException.badRequest("You cannot block yourself");
        if (!users.existsById(targetId)) throw DomainException.notFound("User not found");
        if (!blocks.existsByBlockerIdAndBlockedId(actorId, targetId)) blocks.save(new UserBlock(actorId, targetId));
    }
    @Transactional public void unblock(UUID actorId, UUID targetId) { blocks.deleteById(new com.lynk.backend.model.UserBlockId(actorId, targetId)); }
    @Transactional public Report report(UUID actorId, CreateReportRequest request) {
        boolean targetExists = switch (request.targetType()) {
            case "USER" -> users.existsById(request.targetId());
            case "ACTIVITY" -> activities.existsById(request.targetId());
            case "EVENT" -> events.existsById(request.targetId());
            case "MESSAGE" -> messages.existsById(request.targetId());
            default -> false;
        };
        if (!targetExists) throw DomainException.notFound("Report target not found");
        return reports.save(new Report(actorId, request.targetType(), request.targetId(), request.reason().trim()));
    }
}
