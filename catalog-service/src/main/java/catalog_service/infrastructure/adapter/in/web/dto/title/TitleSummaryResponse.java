package catalog_service.infrastructure.adapter.in.web.dto.title;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Title;
import catalog_service.infrastructure.adapter.in.web.dto.genre.GenreResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TitleSummaryResponse(
        UUID id,
        String originalTitle,
        String localizedTitle,
        MediaType type,
        MediaStatus status,
        AgeRating ageRating,
        Integer durationInMinutes,
        LocalDate releaseDate,
        String posterUrl,
        List<GenreResponse> genres
) {
    public static TitleSummaryResponse from(Title t) {
        return new TitleSummaryResponse(
                t.getId(),
                t.getOriginalTitle(),
                t.getLocalizedTitle(),
                t.getType(),
                t.getStatus(),
                t.getAgeRating(),
                t.effectiveDurationInMinutes(),
                t.getReleaseDate(),
                t.getPosterUrl(),
                t.getGenres().stream().map(GenreResponse::from).toList()
        );
    }
}
