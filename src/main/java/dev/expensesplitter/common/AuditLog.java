package dev.expensesplitter.common;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AuditLog {

    private static final Logger log = LoggerFactory.getLogger("audit");

    private final MeterRegistry metrics;

    public AuditLog(MeterRegistry metrics) {
        this.metrics = metrics;
    }

    public void record(AuditEvent event, Object subject) {
        metrics.counter("audit.events", "event", event.name()).increment();
        if (event.isSuspicious()) {
            log.warn("event={} subject={}", event, subject);
        } else {
            log.info("event={} subject={}", event, subject);
        }
    }
}
