package com.lynk.backend.controller;
import com.lynk.backend.dto.CreateReportRequest;
import com.lynk.backend.model.Report;
import com.lynk.backend.service.AuthContext;
import com.lynk.backend.service.SafetyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;
@RestController @RequestMapping("/api")
public class SafetyController {
    private final SafetyService safety;
    private final AuthContext auth;
    public SafetyController(SafetyService safety, AuthContext auth) { this.safety = safety; this.auth = auth; }
    @PostMapping("/users/{id}/block") public ResponseEntity<Map<String, String>> block(@PathVariable UUID id, HttpServletRequest request) {
        safety.block(auth.requireUser(request), id); return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "BLOCKED"));
    }
    @DeleteMapping("/users/{id}/block") public ResponseEntity<Void> unblock(@PathVariable UUID id, HttpServletRequest request) {
        safety.unblock(auth.requireUser(request), id); return ResponseEntity.noContent().build();
    }
    @PostMapping("/reports") public ResponseEntity<Report> report(@Valid @RequestBody CreateReportRequest body, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(safety.report(auth.requireUser(request), body));
    }
}
