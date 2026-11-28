package kz.ruzgaliyev.Daras.events;

import java.time.Instant;
import java.util.UUID;

/**
 * A fact: "this user registered". Past tense, immutable, self-contained.
 * eventId  -> lets consumers skip duplicates (at-least-once delivery)
 * userId   -> becomes the Kafka key, so all events of one user stay in order
 */
public record UserRegisteredEvent(
        UUID eventId,
        Long userId,
        String email,
        Instant occurredAt) {

    public static UserRegisteredEvent of(Long userId, String email) {
        return new UserRegisteredEvent(UUID.randomUUID(), userId, email, Instant.now());
    }
}
