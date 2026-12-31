package com.lynk.backend.repository;
import com.lynk.backend.model.Friendship;
import com.lynk.backend.model.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface FriendshipRepository extends JpaRepository<Friendship, UUID> {
    Optional<Friendship> findByRequesterIdAndReceiverId(UUID requesterId, UUID receiverId);
    List<Friendship> findByReceiverIdAndStatus(UUID receiverId, FriendshipStatus status);
    @Query("select f from Friendship f where f.status = :status and (f.requesterId = :userId or f.receiverId = :userId)")
    List<Friendship> findForUser(@Param("userId") UUID userId, @Param("status") FriendshipStatus status);
    boolean existsByRequesterIdAndReceiverIdAndStatus(UUID requesterId, UUID receiverId, FriendshipStatus status);
}
