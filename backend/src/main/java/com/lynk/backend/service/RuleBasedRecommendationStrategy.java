package com.lynk.backend.service;
import com.lynk.backend.model.Event;
import com.lynk.backend.model.Interest;
import com.lynk.backend.model.SavedEvent;
import com.lynk.backend.repository.EventRepository;
import com.lynk.backend.repository.InterestRepository;
import com.lynk.backend.repository.SavedEventRepository;
import com.lynk.backend.repository.UserInterestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class RuleBasedRecommendationStrategy implements RecommendationStrategy {
    private final UserInterestRepository userInterests;
    private final InterestRepository interests;
    private final SavedEventRepository savedEvents;
    private final EventRepository events;
    public RuleBasedRecommendationStrategy(UserInterestRepository userInterests, InterestRepository interests, SavedEventRepository savedEvents, EventRepository events) {
        this.userInterests = userInterests; this.interests = interests; this.savedEvents = savedEvents; this.events = events;
    }
    @Override @Transactional(readOnly = true)
    public List<Event> recommend(UUID userId) {
        Set<String> categories = new HashSet<>();
        List<Integer> interestIds = userInterests.findByUserId(userId).stream().map(link -> link.getInterestId()).toList();
        interests.findAllById(interestIds).stream().map(Interest::getCategory).map(String::toLowerCase).forEach(categories::add);
        Set<UUID> savedIds = new HashSet<>();
        for (SavedEvent saved : savedEvents.findByUserId(userId)) {
            savedIds.add(saved.getEventId());
            events.findById(saved.getEventId()).ifPresent(event -> categories.add(event.getCategory().toLowerCase()));
        }
        return events.findAll().stream().filter(event -> "UPCOMING".equals(event.getStatus()))
                .filter(event -> !event.getStartTime().isBefore(OffsetDateTime.now()))
                .filter(event -> categories.contains(event.getCategory().toLowerCase()))
                .filter(event -> !savedIds.contains(event.getId())).sorted(Comparator.comparing(Event::getStartTime)).toList();
    }
}
