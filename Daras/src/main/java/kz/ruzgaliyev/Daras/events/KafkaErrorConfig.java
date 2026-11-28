package kz.ruzgaliyev.Daras.events;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorConfig {

    /**
     * Listener throws -> retry 2 more times, 1 s apart -> publish to "<topic>.DLT" and move on,
     * so one poison message cannot block the partition. Boot wires this bean into the listeners.
     *
     * The destination is spelled out on purpose: Spring Kafka 4's default suffix is "-dlt" (lower case),
     * while the course slides use ".DLT". Same partition number as the failed record, so the DLT topic
     * (see KafkaTopicsConfig) has the same number of partitions.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        var recoverer = new DeadLetterPublishingRecoverer(template,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2));
    }
}
