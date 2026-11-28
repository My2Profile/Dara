package kz.ruzgaliyev.Daras;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import kz.ruzgaliyev.Daras.events.UserEventsListener;
import kz.ruzgaliyev.Daras.events.UserRegisteredEvent;
import kz.ruzgaliyev.Daras.service.AuditLogService;

@ExtendWith(MockitoExtension.class)
class UserEventsListenerTest {

    @Mock JdbcTemplate jdbc;
    @Mock AuditLogService auditLogService;

    private UserEventsListener listener;

    @BeforeEach
    void setUp() {
        listener = new UserEventsListener(jdbc, auditLogService);
    }

    @Test
    void newEvent_isHandled_andAudited() {
        var event = UserRegisteredEvent.of(1L, "a@example.com");
        when(jdbc.update(anyString(), eq(event.eventId()))).thenReturn(1);   // inserted: first time seen

        listener.on(event, 0);

        verify(auditLogService).log(eq(1L), eq("a@example.com"), eq("USER_REGISTERED_EVENT_RECEIVED"),
                eq("USER"), eq(1L), anyString(), eq(null), eq(null));
    }

    @Test
    void duplicateEvent_isSkipped() {
        var event = UserRegisteredEvent.of(1L, "a@example.com");
        when(jdbc.update(anyString(), eq(event.eventId()))).thenReturn(0);   // 0 rows: already processed

        listener.on(event, 0);

        verify(auditLogService, never()).log(eq(1L), anyString(), anyString(), anyString(), eq(1L), anyString(), eq(null), eq(null));
    }

    @Test
    void poisonEvent_throws_soTheErrorHandlerCanRetryAndDeadLetter() {
        var event = UserRegisteredEvent.of(2L, "poison-demo@example.com");
        when(jdbc.update(anyString(), eq(event.eventId()))).thenReturn(1);

        assertThrows(IllegalStateException.class, () -> listener.on(event, 0));
    }
}
