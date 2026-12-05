package search.dto.event;

import java.time.Instant;

public record TitleUpdatedEvent(
        String eventId,
        Instant occurredAt,
        TitlePayload title
) implements CatalogTitleEvent {
}
