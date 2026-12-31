package com.lynk.backend.controller;
import com.lynk.backend.dto.CreateEventRequest;
import com.lynk.backend.model.Event;
import com.lynk.backend.service.AuthContext;
import com.lynk.backend.service.EventService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
@RestController @RequestMapping("/api/events")
public class EventController {
    private final EventService events;
    private final AuthContext auth;
    public EventController(EventService events, AuthContext auth) { this.events = events; this.auth = auth; }
    @GetMapping public List<Event> list(@RequestParam(required = false) String category, @RequestParam(required = false) String district,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @RequestParam(required = false, name = "query") String query,
            @RequestParam(required = false, name = "q") String q) {
        return events.search(category, district, from, to, query != null ? query : q);
    }
    @GetMapping("/{id}") public Event get(@PathVariable UUID id) { return events.get(id); }
    @PostMapping public ResponseEntity<Event> create(@Valid @RequestBody CreateEventRequest body, HttpServletRequest request) {
        auth.requireUser(request); return ResponseEntity.status(HttpStatus.CREATED).body(events.create(body));
    }
    @PostMapping("/{id}/save") public ResponseEntity<Void> save(@PathVariable UUID id, HttpServletRequest request) {
        events.save(auth.requireUser(request), id); return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/{id}/save") public ResponseEntity<Void> unsave(@PathVariable UUID id, HttpServletRequest request) {
        events.unsave(auth.requireUser(request), id); return ResponseEntity.noContent().build();
    }
}
