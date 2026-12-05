package search.dto.event;

import java.time.Instant;

public sealed interface CatalogTitleEvent
        permits TitleCreatedEvent, TitleUpdatedEvent, TitleDeletedEvent {

    String eventId();
    Instant occurredAt();
}