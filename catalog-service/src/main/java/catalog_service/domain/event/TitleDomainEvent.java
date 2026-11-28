package catalog_service.domain.event;

import java.time.Instant;
import java.util.UUID;

public sealed interface TitleDomainEvent
        permits TitleCreatedEvent, TitleUpdatedEvent, TitleDeletedEvent {

    UUID eventId();
    UUID titleId();
    Instant occurredAt();
    String eventType();
}
