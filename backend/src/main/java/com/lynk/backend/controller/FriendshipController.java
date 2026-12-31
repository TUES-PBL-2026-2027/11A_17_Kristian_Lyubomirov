package com.lynk.backend.controller;
import com.lynk.backend.dto.FriendRequest;
import com.lynk.backend.dto.FriendshipDecision;
import com.lynk.backend.model.Friendship;
import com.lynk.backend.service.AuthContext;
import com.lynk.backend.service.FriendshipService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController @RequestMapping("/api/friends")
public class FriendshipController {
    private final FriendshipService friendships;
    private final AuthContext auth;
    public FriendshipController(FriendshipService friendships, AuthContext auth) { this.friendships = friendships; this.auth = auth; }
    @GetMapping public List<Friendship> friends(HttpServletRequest request) { return friendships.friends(auth.requireUser(request)); }
    @GetMapping("/requests") public List<Friendship> incoming(HttpServletRequest request) { return friendships.incoming(auth.requireUser(request)); }
    @PostMapping("/requests") public ResponseEntity<Friendship> request(@Valid @RequestBody FriendRequest body, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(friendships.request(auth.requireUser(request), body.userId()));
    }
    @PutMapping("/requests/{id}") public Friendship decide(@PathVariable UUID id, @Valid @RequestBody FriendshipDecision body, HttpServletRequest request) {
        return friendships.decide(auth.requireUser(request), id, body);
    }
}
