package dev.expensesplitter.auth;

import dev.expensesplitter.common.AuditLog;
import dev.expensesplitter.common.AuditEvent;
import dev.expensesplitter.common.Sha256;
import dev.expensesplitter.user.User;
import dev.expensesplitter.user.UserRepository;
import dev.expensesplitter.user.UserResponse;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.ErrorResponseException;

@Service
public class AuthService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final TokenService tokens;
    private final PasswordEncoder passwords;
    private final Clock clock;
    private final String placeholderHash;
    private final AuditLog audit;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens, TokenService tokens,
            PasswordEncoder passwords, Clock clock, AuditLog audit) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.tokens = tokens;
        this.passwords = passwords;
        this.clock = clock;
        this.placeholderHash = passwords.encode(UUID.randomUUID().toString());
        this.audit = audit;
    }

    UserResponse register(RegisterRequest request) {
        if (tooLong(request.password())) {
            throw failure(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw failure(HttpStatus.CONFLICT, "Email is already registered");
        }
        User user = new User(email, request.displayName().strip(), passwords.encode(request.password()), clock.instant());
        try {
            UserResponse created = UserResponse.from(users.saveAndFlush(user));
            audit.record(AuditEvent.USER_REGISTERED, created.id());
            return created;
        } catch (DataIntegrityViolationException exception) {
            throw failure(HttpStatus.CONFLICT, "Email is already registered");
        }
    }

    TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(normalize(request.email())).orElse(null);
        String storedHash = user == null ? placeholderHash : user.getPasswordHash();
        boolean matches = !tooLong(request.password()) && passwords.matches(request.password(), storedHash);
        if (user == null || !matches) {
            audit.record(AuditEvent.LOGIN_FAILED, Sha256.hex(normalize(request.email())).substring(0, 12));
            throw failure(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        audit.record(AuditEvent.LOGIN_SUCCEEDED, user.getId());
        return tokens.issue(user.getId());
    }

    @Transactional(noRollbackFor = ErrorResponseException.class)
    public TokenResponse refresh(RefreshRequest request) {
        Instant now = clock.instant();
        String hash = Sha256.hex(request.refreshToken());
        UUID userId = refreshTokens.findUserIdByTokenHash(hash).orElseThrow(this::invalidToken);
        users.lockById(userId).orElseThrow(this::invalidToken);
        RefreshToken token = refreshTokens.findByTokenHash(hash).orElseThrow(this::invalidToken);
        boolean rotated = token.isRotated();
        if (refreshTokens.rotate(token.getId(), now) == 0) {
            if (rotated) {
                refreshTokens.revokeAllForUser(userId, now);
                audit.record(AuditEvent.REFRESH_TOKEN_REUSED, userId);
            }
            throw invalidToken();
        }
        if (!token.getExpiresAt().isAfter(now)) {
            throw invalidToken();
        }
        return tokens.issue(token.getUserId());
    }

    @Transactional
    public void logout(RefreshRequest request) {
        refreshTokens.findByTokenHash(Sha256.hex(request.refreshToken()))
                .ifPresent(token -> {
                    refreshTokens.revoke(token.getId(), clock.instant());
                    audit.record(AuditEvent.LOGGED_OUT, token.getUserId());
                });
    }

    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private boolean tooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES;
    }

    private ErrorResponseException invalidToken() {
        return failure(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
    }

    private ErrorResponseException failure(HttpStatus status, String detail) {
        return new ErrorResponseException(status, ProblemDetail.forStatusAndDetail(status, detail), null);
    }
}
