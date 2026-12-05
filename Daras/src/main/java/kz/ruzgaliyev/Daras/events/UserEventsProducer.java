package kz.ruzgaliyev.Daras.events;

import org.springframework.stereotype.Component;


@Component 
public class UserEventsProducer {
    private final org.springframework.kafka.core.KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    public UserEventsProducer(org.springframework.kafka.core.KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserRegisteredEvent(UserRegisteredEvent event) {
        try {
            kafkaTemplate.send(String.valueOf("users.registered"), event.userId(), String.valueOf(event.userId()) )
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        System.err.println("Failed to send UserRegisteredEvent: " + ex.getMessage());
                    } else {
                        System.out.println("UserRegisteredEvent sent successfully: " + event);
                    }
                });
        }
        catch (Exception e) {
            System.err.println("Exception while sending UserRegisteredEvent: " + e.getMessage());
        }
    }
}

