package catalog_service.domain.event;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Genre;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TitleSnapshotPayload(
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
        List<GenrePayload> genres,
        List<SeasonPayload> seasons,
        List<CreditPayload> credits,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt,
        String createdBy,
        String updatedBy
) {
    public record GenrePayload(UUID id, String name, String slug) {
        public static GenrePayload from(Genre g) {
            return new GenrePayload(g.id(), g.name(), g.slug());
        }
    }

    public record CreditPayload(
            UUID id,
            UUID personId,
            String personName,
            CreditRole role,
            String characterName,
            int displayOrder
    ) {
        public static CreditPayload from(Credit c) {
            return new CreditPayload(c.id(), c.personId(), c.personName(), c.role(), c.characterName(), c.displayOrder());
        }
    }

    public record EpisodePayload(
            UUID id,
            int episodeNumber,
            String title,
            String synopsis,
            int durationInMinutes,
            LocalDate releaseDate,
            String thumbnailUrl,
            List<CreditPayload> credits,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        public static EpisodePayload from(Episode e) {
            return new EpisodePayload(
                    e.getId(), e.getEpisodeNumber(), e.getTitle(), e.getSynopsis(),
                    e.getDuration().minutes(), e.getReleaseDate(), e.getThumbnailUrl(),
                    e.getCredits().stream().map(CreditPayload::from).toList(),
                    e.getCreatedAt(), e.getUpdatedAt(), e.getDeletedAt()
            );
        }
    }

    public record SeasonPayload(
            UUID id,
            int seasonNumber,
            String title,
            LocalDate releaseDate,
            String posterUrl,
            List<EpisodePayload> episodes,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        public static SeasonPayload from(Season s) {
            return new SeasonPayload(
                    s.getId(), s.getSeasonNumber(), s.getTitle(), s.getReleaseDate(), s.getPosterUrl(),
                    s.getEpisodes().stream().filter(e -> !e.isDeleted()).map(EpisodePayload::from).toList(),
                    s.getCreatedAt(), s.getUpdatedAt(), s.getDeletedAt()
            );
        }
    }

    public static TitleSnapshotPayload from(Title t) {
        return new TitleSnapshotPayload(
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
                t.getGenres().stream().map(GenrePayload::from).toList(),
                t.getSeasons().stream().filter(s -> !s.isDeleted()).map(SeasonPayload::from).toList(),
                t.getCredits().stream().map(CreditPayload::from).toList(),
                t.getCreatedAt(),
                t.getUpdatedAt(),
                t.getDeletedAt(),
                t.getCreatedBy(),
                t.getUpdatedBy()
        );
    }
}
