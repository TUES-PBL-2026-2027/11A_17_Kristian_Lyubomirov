package com.lynk.backend.service;
import com.lynk.backend.exception.DomainException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AuthTokenService {
    public static final long TOKEN_TTL_SECONDS = 86_400;
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Pattern CLAIMS = Pattern.compile("\\\"sub\\\":\\\"([0-9a-fA-F-]{36})\\\",\\\"exp\\\":(\\d+)");
    private final byte[] secret;
    private final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
    private final Base64.Decoder decoder = Base64.getUrlDecoder();
    public AuthTokenService(@Value("${lynk.jwt.secret:}") String configuredSecret) {
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            this.secret = configuredSecret.getBytes(StandardCharsets.UTF_8);
            if (secret.length < 32) throw new IllegalArgumentException("LYNK_JWT_SECRET must contain at least 32 UTF-8 bytes");
        } else {
            this.secret = new byte[32]; new SecureRandom().nextBytes(this.secret);
        }
    }
    public String issue(UUID userId) {
        long expiry = Instant.now().getEpochSecond() + TOKEN_TTL_SECONDS;
        String header = encoder.encodeToString(HEADER.getBytes(StandardCharsets.UTF_8));
        String payload = encoder.encodeToString(("{\"sub\":\"" + userId + "\",\"exp\":" + expiry + "}").getBytes(StandardCharsets.UTF_8));
        String unsigned = header + "." + payload;
        return unsigned + "." + encoder.encodeToString(sign(unsigned));
    }
    public UUID verify(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3 || !MessageDigest.isEqual(sign(parts[0] + "." + parts[1]), decoder.decode(parts[2]))) throw new IllegalArgumentException();
            String payload = new String(decoder.decode(parts[1]), StandardCharsets.UTF_8);
            Matcher matcher = CLAIMS.matcher(payload);
            if (!matcher.find() || Long.parseLong(matcher.group(2)) < Instant.now().getEpochSecond()) throw new IllegalArgumentException();
            return UUID.fromString(matcher.group(1));
        } catch (RuntimeException exception) {
            throw DomainException.unauthorized("Bearer token is invalid or expired");
        }
    }
    private byte[] sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (Exception exception) { throw new IllegalStateException("JWT signing is unavailable", exception); }
    }
}
