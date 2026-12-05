package kz.ruzgaliyev.Daras.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.stereotype.Component;

@Configuration 
public class KafkaTopicsConfig {
    @Bean
    NewTopic usersRegistered() {
        return TopicBuilder.name("users.registered")
                .partitions(1)
                .replicas(1)
                .build();
    }

}


