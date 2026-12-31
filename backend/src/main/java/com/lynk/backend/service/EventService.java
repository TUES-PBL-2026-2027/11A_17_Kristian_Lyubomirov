package com.lynk.backend.service;
import com.lynk.backend.dto.CreateEventRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.Event;
import com.lynk.backend.model.SavedEvent;
import com.lynk.backend.model.SavedEventId;
import com.lynk.backend.repository.EventRepository;
import com.lynk.backend.repository.SavedEventRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class EventService {
    private final EventRepository events;
    private final SavedEventRepository savedEvents;
    public EventService(EventRepository events, SavedEventRepository savedEvents) { this.events = events; this.savedEvents = savedEvents; }
    @Transactional(readOnly = true)
    public List<Event> search(String category, String district, OffsetDateTime from, OffsetDateTime to, String query) {
        if (from != null && to != null && to.isBefore(from)) throw DomainException.badRequest("to must be on or after from");
        String normalizedCategory = normalize(category);
        String normalizedDistrict = normalize(district);
        String normalizedQuery = normalize(query);

        Specification<Event> specification = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new java.util.ArrayList<>();
            if (normalizedCategory != null) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.<String>get("category")), normalizedCategory.toLowerCase(Locale.ROOT)));
            }
            if (normalizedDistrict != null) {
                predicates.add(criteriaBuilder.equal(
                        criteriaBuilder.lower(root.<String>get("district")), normalizedDistrict.toLowerCase(Locale.ROOT)));
            }
            if (from != null) predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startTime"), from));
            if (to != null) predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("startTime"), to));
            if (normalizedQuery != null) {
                String pattern = "%" + normalizedQuery.toLowerCase(Locale.ROOT) + "%";
                Predicate titleMatches = criteriaBuilder.like(criteriaBuilder.lower(root.<String>get("title")), pattern);
                Predicate descriptionMatches = criteriaBuilder.like(criteriaBuilder.lower(root.<String>get("description")), pattern);
                predicates.add(criteriaBuilder.or(titleMatches, descriptionMatches));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };

        return events.findAll(specification, Sort.by(Sort.Direction.ASC, "startTime"));
    }
    @Transactional(readOnly = true)
    public Event get(UUID id) { return events.findById(id).orElseThrow(() -> DomainException.notFound("Event not found")); }
    @Transactional
    public Event create(CreateEventRequest request) {
        if (request.endTime() != null && request.endTime().isBefore(request.startTime())) throw DomainException.badRequest("endTime must be on or after startTime");
        return events.save(new Event(request.title().trim(), request.description(), request.category().trim(), request.locationName().trim(), request.district(), request.startTime(), request.endTime(), request.price()));
    }
    @Transactional
    public void save(UUID userId, UUID eventId) {
        get(eventId);
        SavedEventId id = new SavedEventId(userId, eventId);
        if (!savedEvents.existsById(id)) savedEvents.save(new SavedEvent(userId, eventId));
    }
    @Transactional
    public void unsave(UUID userId, UUID eventId) { savedEvents.deleteById(new SavedEventId(userId, eventId)); }
    @Transactional(readOnly = true)
    public List<Event> saved(UUID userId) {
        return savedEvents.findByUserId(userId).stream().map(saved -> events.findById(saved.getEventId()).orElse(null)).filter(java.util.Objects::nonNull).toList();
    }
    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
