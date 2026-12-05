package kz.ruzgaliyev.Daras.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.stereotype.Component;

@Configuration 
public class KafkaTopicsConfig {
    @Bean
    NewTopic users.registered() {
        return TopicBuilder.name("users.registered")
                .partitions(1)
                .replicas(1)
                .build();
    }

}

@Component 
public class UserEventsProducer {
    private final org.springframework.kafka.core.KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    public UserEventsProducer(org.springframework.kafka.core.KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishUserRegisteredEvent(UserRegisteredEvent event) {
        try {
            kafkaTemplate.send("users.registered", event.userId(), event)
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
