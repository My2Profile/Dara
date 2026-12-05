package kz.ruzgaliyev.Daras.events;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEvent(UUID eventId, Long userId, String email, Instant occurredAt) {
    
    public static UserRegisteredEvent of(Long userId, String email) {
        return new UserRegisteredEvent(UUID.randomUUID(), userId, email, Instant.now());
    }

}
