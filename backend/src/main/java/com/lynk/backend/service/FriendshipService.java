package com.lynk.backend.service;
import com.lynk.backend.dto.FriendshipDecision;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.*;
import com.lynk.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class FriendshipService {
    private final FriendshipRepository friendships;
    private final UserRepository users;
    private final UserBlockRepository blocks;
    private final NotificationRepository notifications;
    public FriendshipService(FriendshipRepository friendships, UserRepository users, UserBlockRepository blocks, NotificationRepository notifications) {
        this.friendships = friendships; this.users = users; this.blocks = blocks; this.notifications = notifications;
    }
    @Transactional
    public Friendship request(UUID actorId, UUID receiverId) {
        if (actorId.equals(receiverId)) throw DomainException.badRequest("You cannot send a friend request to yourself");
        if (!users.existsById(receiverId)) throw DomainException.notFound("User not found");
        if (blocks.existsByBlockerIdAndBlockedId(actorId, receiverId) || blocks.existsByBlockerIdAndBlockedId(receiverId, actorId)) throw DomainException.forbidden("Friend request is unavailable");
        if (friendships.findByRequesterIdAndReceiverId(actorId, receiverId).isPresent() || friendships.findByRequesterIdAndReceiverId(receiverId, actorId).isPresent()) {
            throw DomainException.conflict("A friendship request or friendship already exists");
        }
        Friendship friendship = friendships.save(new Friendship(actorId, receiverId));
        notifications.save(new Notification(receiverId, "FRIEND_REQUEST", "New friend request", "You received a friend request."));
        return friendship;
    }
    @Transactional
    public Friendship decide(UUID actorId, UUID requestId, FriendshipDecision decision) {
        Friendship friendship = friendships.findById(requestId).orElseThrow(() -> DomainException.notFound("Friend request not found"));
        if (!friendship.getReceiverId().equals(actorId)) throw DomainException.forbidden("Only the recipient can answer this request");
        if (blocks.existsByBlockerIdAndBlockedId(friendship.getRequesterId(), friendship.getReceiverId())
                || blocks.existsByBlockerIdAndBlockedId(friendship.getReceiverId(), friendship.getRequesterId())) {
            throw DomainException.forbidden("This friendship request is unavailable");
        }
        if (friendship.getStatus() != FriendshipStatus.PENDING) throw DomainException.conflict("Friend request is no longer pending");
        if (decision.status() != FriendshipStatus.ACCEPTED && decision.status() != FriendshipStatus.REJECTED) throw DomainException.badRequest("status must be ACCEPTED or REJECTED");
        friendship.setStatus(decision.status());
        if (decision.status() == FriendshipStatus.ACCEPTED) notifications.save(new Notification(friendship.getRequesterId(), "FRIEND_ACCEPTED", "Friend request accepted", "Your friend request was accepted."));
        return friendship;
    }
    @Transactional(readOnly = true)
    public List<Friendship> friends(UUID userId) {
        return friendships.findForUser(userId, FriendshipStatus.ACCEPTED).stream()
                .filter(friendship -> !blocks.existsByBlockerIdAndBlockedId(friendship.getRequesterId(), friendship.getReceiverId()))
                .filter(friendship -> !blocks.existsByBlockerIdAndBlockedId(friendship.getReceiverId(), friendship.getRequesterId())).toList();
    }
    @Transactional(readOnly = true)
    public List<Friendship> incoming(UUID userId) { return friendships.findByReceiverIdAndStatus(userId, FriendshipStatus.PENDING); }
}
