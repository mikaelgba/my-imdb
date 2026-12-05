package search.dto.event;

import java.time.Instant;

public record TitleCreatedEvent(
        String eventId,
        Instant occurredAt,
        TitlePayload title
) implements CatalogTitleEvent {
}
