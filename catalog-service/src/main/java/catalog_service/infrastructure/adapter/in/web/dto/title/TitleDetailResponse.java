package catalog_service.infrastructure.adapter.in.web.dto.title;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Title;
import catalog_service.infrastructure.adapter.in.web.dto.Credit.CreditResponse;
import catalog_service.infrastructure.adapter.in.web.dto.Season.SeasonResponse;
import catalog_service.infrastructure.adapter.in.web.dto.genre.GenreResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TitleDetailResponse(
        UUID id,
        String originalTitle,
        String localizedTitle,
        String synopsis,
        MediaType type,
        MediaStatus status,
        AgeRating ageRating,
        Integer durationInMinutes,
        LocalDate releaseDate,
        String posterUrl,
        String bannerUrl,
        List<GenreResponse> genres,
        List<CreditResponse> credits,
        List<SeasonResponse> seasons,
        String createdBy,
        String updatedBy
) {
    public static TitleDetailResponse from(Title t) {
        return new TitleDetailResponse(
                t.getId(),
                t.getOriginalTitle(),
                t.getLocalizedTitle(),
                t.getSynopsis(),
                t.getType(),
                t.getStatus(),
                t.getAgeRating(),
                t.effectiveDurationInMinutes(),
                t.getReleaseDate(),
                t.getPosterUrl(),
                t.getBannerUrl(),
                t.getGenres().stream().map(GenreResponse::from).toList(),
                t.getCredits().stream().map(CreditResponse::from).toList(),
                t.getSeasons().stream()
                        .filter(s -> !s.isDeleted())
                        .map(SeasonResponse::from)
                        .toList(),
                t.getCreatedBy(),
                t.getUpdatedBy()
        );
    }
}
