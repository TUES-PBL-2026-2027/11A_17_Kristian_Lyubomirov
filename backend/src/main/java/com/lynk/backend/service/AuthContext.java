package com.lynk.backend.service;
import com.lynk.backend.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.util.UUID;
@Component
public class AuthContext {
    private final AuthTokenService tokens;
    public AuthContext(AuthTokenService tokens) { this.tokens = tokens; }
    public UUID requireUser(HttpServletRequest request) {
        UUID userId = optionalUser(request);
        if (userId == null) throw DomainException.unauthorized("A valid Bearer token is required");
        return userId;
    }
    public UUID optionalUser(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null) return null;
        if (!authorization.startsWith("Bearer ") || authorization.length() <= 7) throw DomainException.unauthorized("A valid Bearer token is required");
        return tokens.verify(authorization.substring(7).trim());
    }
}
