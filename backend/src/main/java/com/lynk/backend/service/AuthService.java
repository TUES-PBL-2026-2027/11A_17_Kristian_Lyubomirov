package com.lynk.backend.service;
import com.lynk.backend.dto.AuthResponse;
import com.lynk.backend.dto.LoginRequest;
import com.lynk.backend.dto.RegisterRequest;
import com.lynk.backend.exception.DomainException;
import com.lynk.backend.model.Profile;
import com.lynk.backend.model.User;
import com.lynk.backend.repository.ProfileRepository;
import com.lynk.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final PasswordEncoder passwords;
    private final AuthTokenService tokens;
    public AuthService(UserRepository users, ProfileRepository profiles, PasswordEncoder passwords, AuthTokenService tokens) {
        this.users = users; this.profiles = profiles; this.passwords = passwords; this.tokens = tokens;
    }
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String username = request.username().trim();
        if (users.existsByEmailIgnoreCase(email)) throw DomainException.conflict("Email is already registered");
        if (users.existsByUsernameIgnoreCase(username)) throw DomainException.conflict("Username is already taken");
        User user = users.save(new User(email, username, passwords.encode(request.password())));
        profiles.save(new Profile(user.getId(), request.displayName().trim()));
        return tokenFor(user);
    }
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim()).orElse(null);
        if (user == null || user.isAnonymized() || !passwords.matches(request.password(), user.getPasswordHash())) {
            throw DomainException.unauthorized("Email or password is incorrect");
        }
        return tokenFor(user);
    }
    private AuthResponse tokenFor(User user) { return new AuthResponse(tokens.issue(user.getId()), "Bearer", AuthTokenService.TOKEN_TTL_SECONDS, user.getId()); }
}
