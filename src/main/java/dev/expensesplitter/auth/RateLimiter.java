package dev.expensesplitter.auth;

import dev.expensesplitter.common.Sha256;
import dev.expensesplitter.common.AuditLog;
import dev.expensesplitter.common.AuditEvent;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponseException;

@Component
public class RateLimiter {

    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final int MAX_KEYS = 10_000;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock;
    private final AuditLog audit;

    public RateLimiter(Clock clock, AuditLog audit) {
        this.clock = clock;
        this.audit = audit;
    }

    public void check(String key, int limit) {
        Instant now = clock.instant();
        if (windows.size() >= MAX_KEYS) {
            windows.values().removeIf(window -> window.expired(now));
            if (windows.size() >= MAX_KEYS && !windows.containsKey(key)) {
                throw tooManyRequests();
            }
        }
        Window current = windows.compute(key, (ignored, window) ->
                window == null || window.expired(now)
                        ? new Window(now.plus(WINDOW), 1)
                        : new Window(window.resetsAt(), window.count() + 1));
        if (current.count() > limit) {
            audit.record(AuditEvent.RATE_LIMITED, Sha256.hex(key).substring(0, 12));
            throw tooManyRequests();
        }
    }

    private ErrorResponseException tooManyRequests() {
        HttpStatus status = HttpStatus.TOO_MANY_REQUESTS;
        ErrorResponseException exception = new ErrorResponseException(
                status, ProblemDetail.forStatusAndDetail(status, "Too many requests"), null);
        exception.getHeaders().set(HttpHeaders.RETRY_AFTER, String.valueOf(WINDOW.toSeconds()));
        return exception;
    }

    private record Window(Instant resetsAt, int count) {

        boolean expired(Instant now) {
            return !now.isBefore(resetsAt);
        }
    }
}
