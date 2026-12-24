package com.nexgile.wealthagent.service;

import com.nexgile.wealthagent.repository.WealthJdbcRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AuthService {

    public record UserProfile(
            String id,
            String email,
            String fullName,
            String authProvider,
            String roleName,
            String avatarUrl
    ) {}

    public record AuthResponse(
            String token,
            UserProfile user,
            String authMode
    ) {}

    private final JdbcTemplate jdbc;
    private final WealthJdbcRepository wealthRepo;
    private final String jwtSecret;
    private final String googleClientId;
    private final RestClient restClient = RestClient.create();

    public AuthService(
            JdbcTemplate jdbc,
            WealthJdbcRepository wealthRepo,
            @Value("${app.auth.jwt-secret:NexgileWealthAgentStartupSecretKey2026ForHmacSigning!}") String jwtSecret,
            @Value("${app.auth.google-client-id:not-configured}") String googleClientId
    ) {
        this.jdbc = jdbc;
        this.wealthRepo = wealthRepo;
        this.jwtSecret = jwtSecret;
        this.googleClientId = googleClientId;
        seedFounderIfMissing();
    }

    private void seedFounderIfMissing() {
        try {
            Integer count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, "prakash@nexgile.ai");
            if (count != null && count == 0) {
                String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " IST";
                jdbc.update(
                        "INSERT INTO users (id, email, full_name, password_hash, auth_provider, role_name, avatar_url, created_at) VALUES (?, ?, ?, ?, 'LOCAL', ?, '', ?)",
                        "USR-FOUNDER", "prakash@nexgile.ai", "Prakash Chakali", hashPassword("Prakash123.", "prakash@nexgile.ai"),
                        "Financial / Senior Advisor", now
                );
            }
        } catch (Exception ignored) {
            // Table may not be initialized yet during early bean construction
        }
    }

    public AuthResponse register(String email, String fullName, String password, String roleName) {
        seedFounderIfMissing();
        String cleanEmail = email.trim().toLowerCase();
        if (cleanEmail.isBlank() || password == null || password.length() < 6) {
            throw new IllegalArgumentException("Valid email and password (min 6 chars) are required.");
        }
        Integer existing = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, cleanEmail);
        if (existing != null && existing > 0) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        String id = "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " IST";
        String role = (roleName == null || roleName.isBlank()) ? "Individual Client / Household Owner" : roleName;
        String name = (fullName == null || fullName.isBlank()) ? cleanEmail.split("@")[0] : fullName.trim();

        jdbc.update(
                "INSERT INTO users (id, email, full_name, password_hash, auth_provider, role_name, avatar_url, created_at) VALUES (?, ?, ?, ?, 'LOCAL', ?, '', ?)",
                id, cleanEmail, name, hashPassword(password, cleanEmail), role, now
        );
        wealthRepo.recordAuditEvent(name, role, "USER_REGISTERED", id, "Registered new account for " + cleanEmail);
        UserProfile profile = new UserProfile(id, cleanEmail, name, "LOCAL", role, "");
        return new AuthResponse(issueToken(profile), profile, "EMAIL_PASSWORD");
    }

    public AuthResponse login(String email, String password) {
        seedFounderIfMissing();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM users WHERE email = ?", cleanEmail);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password.");
        }
        Map<String, Object> row = rows.get(0);
        String expectedHash = String.valueOf(row.get("password_hash"));
        String actualHash = hashPassword(password == null ? "" : password, cleanEmail);
        if (!MessageDigest.isEqual(expectedHash.getBytes(StandardCharsets.UTF_8), actualHash.getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        UserProfile profile = mapRow(row);
        wealthRepo.recordAuditEvent(profile.fullName(), profile.roleName(), "USER_LOGIN", profile.id(),
                "Authenticated via Email/Password");
        return new AuthResponse(issueToken(profile), profile, "EMAIL_PASSWORD");
    }

    @SuppressWarnings("unchecked")
    public AuthResponse googleSignIn(String idToken, String fallbackEmail, String fallbackName, String fallbackRole) {
        seedFounderIfMissing();
        String email = fallbackEmail;
        String name = fallbackName;
        String avatar = "";
        String mode = "GOOGLE_DEMO_MODE";

        if (idToken != null && !idToken.isBlank() && !"demo-google-token".equals(idToken)) {
            Map<String, Object> tokenInfo = restClient.get()
                    .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}", idToken)
                    .retrieve()
                    .body(Map.class);
            if (tokenInfo == null || tokenInfo.get("email") == null) {
                throw new IllegalArgumentException("Google ID token verification failed.");
            }
            if (!"not-configured".equals(googleClientId) && !googleClientId.equals(tokenInfo.get("aud"))) {
                throw new IllegalArgumentException("Google token audience mismatch.");
            }
            email = String.valueOf(tokenInfo.get("email"));
            name = String.valueOf(tokenInfo.getOrDefault("name", email.split("@")[0]));
            avatar = String.valueOf(tokenInfo.getOrDefault("picture", ""));
            mode = "GOOGLE_OAUTH_VERIFIED";
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Google account email is required.");
        }
        String cleanEmail = email.trim().toLowerCase();
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM users WHERE email = ?", cleanEmail);
        UserProfile profile;
        if (rows.isEmpty()) {
            String id = "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " IST";
            String role = (fallbackRole == null || fallbackRole.isBlank()) ? "Financial / Senior Advisor" : fallbackRole;
            String displayName = (name == null || name.isBlank()) ? cleanEmail.split("@")[0] : name;
            jdbc.update(
                    "INSERT INTO users (id, email, full_name, password_hash, auth_provider, role_name, avatar_url, created_at) VALUES (?, ?, ?, 'GOOGLE_OAUTH', 'GOOGLE', ?, ?, ?)",
                    id, cleanEmail, displayName, role, avatar, now
            );
            profile = new UserProfile(id, cleanEmail, displayName, "GOOGLE", role, avatar);
        } else {
            profile = mapRow(rows.get(0));
        }
        wealthRepo.recordAuditEvent(profile.fullName(), profile.roleName(), "GOOGLE_SIGN_IN", profile.id(),
                "Authenticated via " + mode);
        return new AuthResponse(issueToken(profile), profile, mode);
    }

    public UserProfile verifyToken(String bearerHeader) {
        if (bearerHeader == null || !bearerHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing Bearer token");
        }
        String token = bearerHeader.substring(7);
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Malformed session token");
        }
        String payload = parts[0];
        String sig = parts[1];
        if (!sign(payload).equals(sig)) {
            throw new IllegalArgumentException("Invalid session signature");
        }
        String decoded = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
        String[] fields = decoded.split("\\|");
        if (fields.length < 3) {
            throw new IllegalArgumentException("Invalid token payload");
        }
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM users WHERE id = ?", fields[0]);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("User session expired");
        }
        return mapRow(rows.get(0));
    }

    private UserProfile mapRow(Map<String, Object> row) {
        return new UserProfile(
                String.valueOf(row.get("id")),
                String.valueOf(row.get("email")),
                String.valueOf(row.get("full_name")),
                String.valueOf(row.get("auth_provider")),
                String.valueOf(row.get("role_name")),
                String.valueOf(row.getOrDefault("avatar_url", ""))
        );
    }

    private String hashPassword(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), 10000, 256);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    private String issueToken(UserProfile user) {
        String raw = user.id() + "|" + user.email() + "|" + Instant.now().getEpochSecond();
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        return payload + "." + sign(payload);
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] sig = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(sig);
        } catch (Exception e) {
            throw new IllegalStateException("Token signing failed", e);
        }
    }
}
