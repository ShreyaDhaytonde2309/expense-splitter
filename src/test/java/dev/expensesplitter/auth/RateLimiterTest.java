package dev.expensesplitter.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import dev.expensesplitter.common.AuditLog;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.web.ErrorResponseException;

class RateLimiterTest {

    @Test
    void blocksAboveTheLimitAndRecoversInTheNextWindow() {
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        Clock clock = mock(Clock.class);
        when(clock.instant()).thenReturn(start);
        RateLimiter limiter = new RateLimiter(clock, mock(AuditLog.class));

        limiter.check("scope:key", 2);
        limiter.check("scope:key", 2);
        assertThatThrownBy(() -> limiter.check("scope:key", 2)).isInstanceOf(ErrorResponseException.class);

        when(clock.instant()).thenReturn(start.plusSeconds(60));
        assertThatCode(() -> limiter.check("scope:key", 2)).doesNotThrowAnyException();
    }
}
