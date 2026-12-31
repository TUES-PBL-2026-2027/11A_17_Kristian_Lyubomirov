package com.lynk.backend.service;
import com.lynk.backend.dto.*;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.*;
import com.lynk.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class UserService {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final InterestRepository interests;
    private final UserInterestRepository userInterests;
    private final FriendshipRepository friendships;
    private final UserBlockRepository blocks;
    public UserService(UserRepository users, ProfileRepository profiles, InterestRepository interests,
                       UserInterestRepository userInterests, FriendshipRepository friendships, UserBlockRepository blocks) {
        this.users = users; this.profiles = profiles; this.interests = interests;
        this.userInterests = userInterests; this.friendships = friendships; this.blocks = blocks;
    }
    @Transactional(readOnly = true)
    public UserProfileResponse get(UUID id, UUID viewerId) {
        User user = users.findById(id).orElseThrow(() -> DomainException.notFound("User not found"));
        Profile profile = profiles.findByUserId(id).orElseThrow(() -> DomainException.notFound("Profile not found"));
        boolean self = id.equals(viewerId);
        boolean friend = isFriend(id, viewerId);
        if (!self && (blocks.existsByBlockerIdAndBlockedId(id, viewerId) || blocks.existsByBlockerIdAndBlockedId(viewerId, id))) {
            throw DomainException.forbidden("Profile is unavailable");
        }
        if (!self && (("PRIVATE".equals(profile.getVisibility())) || ("FRIENDS_ONLY".equals(profile.getVisibility()) && !friend))) {
            throw DomainException.forbidden("Profile is not visible to this user");
        }
        return response(user, profile, self);
    }
    @Transactional(readOnly = true)
    public List<UserProfileResponse> search(String query, UUID viewerId) {
        if (query == null || query.isBlank()) return List.of();
        return users.findTop20ByUsernameContainingIgnoreCaseAndAnonymizedFalse(query.trim()).stream()
                .filter(user -> !user.getId().equals(viewerId))
                .filter(user -> !blocks.existsByBlockerIdAndBlockedId(viewerId, user.getId()) && !blocks.existsByBlockerIdAndBlockedId(user.getId(), viewerId))
                .map(user -> profiles.findByUserId(user.getId()).orElse(null))
                .filter(Objects::nonNull).filter(profile -> "PUBLIC".equals(profile.getVisibility()))
                .map(profile -> users.findById(profile.getUserId()).map(user -> response(user, profile, false)).orElse(null))
                .filter(Objects::nonNull).toList();
    }
    @Transactional
    public UserProfileResponse update(UUID id, UUID actorId, ProfileUpdateRequest request) {
        requireOwner(id, actorId);
        User user = users.findById(id).orElseThrow(() -> DomainException.notFound("User not found"));
        Profile profile = profiles.findByUserId(id).orElseThrow(() -> DomainException.notFound("Profile not found"));
        profile.update(request.displayName().trim(), request.bio(), request.avatarUrl(), request.cityArea(),
                request.visibility(), request.themePreference(), request.locationAllowed());
        return response(user, profile, true);
    }
    @Transactional(readOnly = true)
    public List<InterestResponse> listInterests() {
        return interests.findAllByOrderByCategoryAscNameAsc().stream().map(this::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public List<InterestResponse> getInterests(UUID id, UUID actorId) {
        requireOwner(id, actorId);
        if (!users.existsById(id)) throw DomainException.notFound("User not found");
        return interestEntities(id).stream().map(this::toResponse).toList();
    }
    @Transactional
    public List<InterestResponse> assignInterests(UUID id, UUID actorId, Set<Integer> ids) {
        requireOwner(id, actorId);
        if (!users.existsById(id)) throw DomainException.notFound("User not found");
        List<Interest> matches = interests.findAllById(ids);
        if (matches.size() != ids.size()) throw DomainException.badRequest("One or more interest IDs do not exist");
        userInterests.deleteByUserId(id);
        matches.forEach(interest -> userInterests.save(new UserInterest(id, interest.getId())));
        return matches.stream().map(this::toResponse).toList();
    }
    public List<Interest> interestEntities(UUID userId) {
        List<Integer> ids = userInterests.findByUserId(userId).stream().map(UserInterest::getInterestId).toList();
        return interests.findAllById(ids);
    }
    private UserProfileResponse response(User user, Profile profile, boolean self) {
        return new UserProfileResponse(user.getId(), user.getUsername(), user.isAnonymized(), profile.getDisplayName(),
                profile.getBio(), profile.getAvatarUrl(), self || profile.isLocationAllowed() ? profile.getCityArea() : null, profile.getVisibility(),
                profile.getThemePreference(), profile.isLocationAllowed(), interestEntities(user.getId()).stream().map(this::toResponse).toList());
    }
    private InterestResponse toResponse(Interest interest) { return new InterestResponse(interest.getId(), interest.getName(), interest.getCategory()); }
    private boolean isFriend(UUID first, UUID second) {
        return friendships.findForUser(first, FriendshipStatus.ACCEPTED).stream()
                .anyMatch(friendship -> friendship.getRequesterId().equals(second) || friendship.getReceiverId().equals(second));
    }
    private void requireOwner(UUID id, UUID actorId) { if (!id.equals(actorId)) throw DomainException.forbidden("You can only change your own account"); }
}
