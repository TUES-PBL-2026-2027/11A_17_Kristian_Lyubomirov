package com.lynk.backend.repository;
import com.lynk.backend.model.UserInterest;
import com.lynk.backend.model.UserInterestId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface UserInterestRepository extends JpaRepository<UserInterest, UserInterestId> {
    List<UserInterest> findByUserId(UUID userId);
    void deleteByUserId(UUID userId);
}
