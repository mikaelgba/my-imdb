package search.dto.event;

import java.time.Instant;

public record TitleDeletedEvent(
        String eventId,
        String titleId,
        Instant occurredAt
) implements CatalogTitleEvent {
}
