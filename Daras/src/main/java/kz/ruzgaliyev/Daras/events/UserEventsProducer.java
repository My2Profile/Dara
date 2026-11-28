package kz.ruzgaliyev.Daras.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class UserEventsProducer {

    private static final Logger log = LoggerFactory.getLogger(UserEventsProducer.class);

    private final KafkaTemplate<String, UserRegisteredEvent> kafka;

    public UserEventsProducer(KafkaTemplate<String, UserRegisteredEvent> kafka) {
        this.kafka = kafka;
    }

    /**
     * Fire-and-forget: registration must not fail because Kafka is down.
     * The known weakness (dual write): if the app crashes between the DB commit and this call,
     * the event is lost. The complete fix is a transactional outbox.
     */
    public void publish(UserRegisteredEvent event) {
        try {
            kafka.send(KafkaTopicsConfig.USERS_REGISTERED, String.valueOf(event.userId()), event)   // key = userId
                 .whenComplete((result, ex) -> {                                                    // send() is async
                     if (ex != null) {
                         log.error("Could not publish event {}: {}", event.eventId(), ex.toString());
                     } else {
                         log.info("Published {} to partition {} offset {}", event.eventId(),
                                 result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                     }
                 });
        } catch (RuntimeException ex) {
            // thrown synchronously when metadata cannot be fetched within max.block.ms
            log.error("Kafka unavailable, event {} not published: {}", event.eventId(), ex.toString());
        }
    }
}
