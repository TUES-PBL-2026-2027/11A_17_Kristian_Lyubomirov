package com.lynk.backend.repository;
import com.lynk.backend.model.SavedEvent;
import com.lynk.backend.model.SavedEventId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface SavedEventRepository extends JpaRepository<SavedEvent, SavedEventId> { List<SavedEvent> findByUserId(UUID userId); }
