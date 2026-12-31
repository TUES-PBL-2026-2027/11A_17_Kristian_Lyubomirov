package com.lynk.backend.repository;
import com.lynk.backend.model.ConnectLobby;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface ConnectLobbyRepository extends JpaRepository<ConnectLobby, UUID> { Optional<ConnectLobby> findByActivityId(UUID activityId); }
