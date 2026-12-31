package com.lynk.backend.repository;
import com.lynk.backend.model.UserBlock;
import com.lynk.backend.model.UserBlockId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface UserBlockRepository extends JpaRepository<UserBlock, UserBlockId> {
    boolean existsByBlockerIdAndBlockedId(UUID blockerId, UUID blockedId);
}
