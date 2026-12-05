package kz.ruzgaliyev.Daras.events;

import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;

public class UserEventsListener {
    private static final Logger log = LoggerFactory.getLogger(UserEventsListener.class);

    @KafkaListener(topics = "users.registered", groupId = "user-events-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleUserRegisteredEvent(UserRegisteredEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {
        log.info("Received UserRegisteredEvent: {}", event);
        // Here you can add logic to handle the event, e.g., send a welcome email, update analytics, etc.
    }

}
