package catalog_service.domain.event;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record TitleCreatedEvent(
        UUID eventId,
        UUID titleId,
        String originalTitle,
        String localizedTitle,
        MediaType mediaType,
        MediaStatus status,
        AgeRating ageRating,
        Integer durationInMinutes,
        LocalDate releaseDate,
        String posterUrl,
        Set<String> genreSlugs,
        Instant occurredAt
) implements TitleDomainEvent {
    @Override
    public String eventType() {
        return "TITLE_CREATED";
    }
}
