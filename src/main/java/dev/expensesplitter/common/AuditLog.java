package dev.expensesplitter.common;

import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronization;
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
        if (!event.isSuspicious() && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    write(event, subject);
                }
            });
            return;
        }
        write(event, subject);
    }

    private void write(AuditEvent event, Object subject) {
        metrics.counter("audit.events", "event", event.name()).increment();
        if (event.isSuspicious()) {
            log.warn("event={} subject={}", event, subject);
        } else {
            log.info("event={} subject={}", event, subject);
        }
    }
}
