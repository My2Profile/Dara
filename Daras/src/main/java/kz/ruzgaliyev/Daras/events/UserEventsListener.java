package kz.ruzgaliyev.Daras.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import kz.ruzgaliyev.Daras.service.AuditLogService;

@Component
public class UserEventsListener {

    private static final Logger log = LoggerFactory.getLogger(UserEventsListener.class);

    private final JdbcTemplate jdbc;
    private final AuditLogService auditLogService;

    public UserEventsListener(JdbcTemplate jdbc, AuditLogService auditLogService) {
        this.jdbc = jdbc;
        this.auditLogService = auditLogService;
    }

    /**
     * Own consumer group: it keeps its own offset, independent of any other service reading the topic.
     * @Transactional: the dedupe row and the audit row commit together, and a failure rolls back BOTH,
     * so a retry is not mistaken for a duplicate.
     */
    @KafkaListener(topics = KafkaTopicsConfig.USERS_REGISTERED, groupId = "audit-service")
    @Transactional
    public void on(UserRegisteredEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {

        // Idempotent consumer: 0 rows inserted = we have already handled this eventId.
        int inserted = jdbc.update(
                "INSERT INTO processed_events (event_id, handled_at) VALUES (?, now()) ON CONFLICT DO NOTHING",
                event.eventId());
        if (inserted == 0) {
            log.info("Duplicate event {} skipped", event.eventId());
            return;
        }

        // Poison-message demo: this event can never be processed -> retries, then the dead-letter topic.
        if (event.email() != null && event.email().contains("poison")) {
            throw new IllegalStateException("Cannot process event " + event.eventId());
        }

        auditLogService.log(event.userId(), event.email(), "USER_REGISTERED_EVENT_RECEIVED", "USER",
                event.userId(), "Consumed users.registered from partition " + partition, null, null);
        log.info("Handled event {} for user {} (partition {})", event.eventId(), event.email(), partition);
    }
}
