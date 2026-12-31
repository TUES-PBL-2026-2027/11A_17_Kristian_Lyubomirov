package com.lynk.backend.repository;
import com.lynk.backend.model.LobbyMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface LobbyMessageRepository extends JpaRepository<LobbyMessage, UUID> { List<LobbyMessage> findByLobbyIdAndDeletedFalseOrderByCreatedAtAsc(UUID lobbyId); }
