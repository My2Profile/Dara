package kz.ruzgaliyev.Daras.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

@Component
public class UserEventsListener {
    private static final Logger log = LoggerFactory.getLogger(UserEventsListener.class);
    private final JdbcTemplate jdbc;

    public UserEventsListener(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @KafkaListener(topics = "users.registered", groupId = "audit-service")
    @Transactional 
    public void handleUserRegisteredEvent(UserRegisteredEvent event,
                                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        log.info("Received UserRegisteredEvent {} from partition {}", event, partition);
        int inserted = jdbc.update(
            "INSERT INTO processed_events (event_id) VALUES (?) ON CONFLICT DO NOTHING",
            event.eventId()
        );
        if (inserted == 0) {
            log.info("Event {} has already been processed. Skipping.", event.eventId());
            return;
        }
    }
}