package com.lynk.backend.service;
import com.lynk.backend.model.Event;
import java.util.List;
import java.util.UUID;
public interface RecommendationStrategy { List<Event> recommend(UUID userId); }
