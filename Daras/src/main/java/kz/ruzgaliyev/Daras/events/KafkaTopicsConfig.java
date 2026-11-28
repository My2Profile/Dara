package kz.ruzgaliyev.Daras.events;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    public static final String USERS_REGISTERED = "users.registered";

    /** 3 partitions = at most 3 consumers of one group read in parallel. KafkaAdmin creates it at startup. */
    @Bean
    NewTopic usersRegistered() {
        return TopicBuilder.name(USERS_REGISTERED).partitions(3).replicas(1).build();
    }

    /**
     * Dead-letter topic. DeadLetterPublishingRecoverer writes to the SAME partition number as the
     * failed record, so this topic needs at least as many partitions as the original.
     */
    @Bean
    NewTopic usersRegisteredDlt() {
        return TopicBuilder.name(USERS_REGISTERED + ".DLT").partitions(3).replicas(1).build();
    }
}
