package catalog_service.domain.event;

import java.time.Instant;
import java.util.UUID;

public record TitleDeletedEvent(UUID eventId, UUID titleId, Instant occurredAt) implements TitleDomainEvent {
    @Override
    public String eventType() {
        return "TITLE_DELETED";
    }
}
