package search.dto.event;

import search.model.*;
import search.model.TitleDocument.CatalogTitleSnapshot;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record TitlePayload(
        String id,
        String originalTitle,
        String localizedTitle,
        String synopsis,
        TitleType type,
        String status,
        String ageRating,
        Integer durationInMinutes,
        LocalDate releaseDate,
        String posterUrl,
        String bannerUrl,
        List<GenrePayload> genres,
        List<SeasonPayload> seasons,
        List<CreditPayload> credits,
        // Campos que ainda vou implementar no Catalog (via Score Aggregator) - nulos se ausentes no JSON
        Double averageRating,
        Long totalVotes,
        Double averageRatingRecent,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt,
        String createdBy,
        String updatedBy
) {

    public CatalogTitleSnapshot toSnapshot() {
        List<GenreItem> mappedGenres = genres == null ? List.of() : genres.stream()
                .map(g -> new GenreItem(g.id(), g.name(), g.slug()))
                .toList();

        List<CreditItem> mappedCredits = credits == null ? List.of() : credits.stream()
                .map(CreditPayload::toDomainItem)
                .toList();

        List<SeasonItem> activeSeasons = seasons == null ? List.of() : seasons.stream()
                .filter(season -> season.deletedAt() == null)
                .map(SeasonPayload::toDomainItem)
                .toList();

        return new CatalogTitleSnapshot(
                id,
                originalTitle,
                localizedTitle,
                synopsis,
                type,
                status,
                ageRating,
                durationInMinutes,
                releaseDate,
                posterUrl,
                bannerUrl,
                mappedGenres,
                activeSeasons,
                mappedCredits,
                averageRating,
                totalVotes,
                averageRatingRecent,
                createdAt,
                updatedAt
        );
    }

    public record GenrePayload(
            String id,
            String name,
            String slug
    ) {
    }

    public record SeasonPayload(
            String id,
            Integer seasonNumber,
            String title,
            LocalDate releaseDate,
            String posterUrl,
            List<EpisodePayload> episodes,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        public SeasonItem toDomainItem() {
            List<EpisodeItem> activeEpisodes = episodes == null ? List.of() : episodes.stream()
                    .filter(ep -> ep.deletedAt() == null)
                    .map(EpisodePayload::toDomainItem)
                    .toList();

            return new SeasonItem(
                    id,
                    seasonNumber,
                    title,
                    releaseDate,
                    posterUrl,
                    activeEpisodes
            );
        }
    }

    public record EpisodePayload(
            String id,
            Integer episodeNumber,
            String title,
            String synopsis,
            Integer durationInMinutes,
            LocalDate releaseDate,
            String thumbnailUrl,
            List<CreditPayload> credits,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        public EpisodeItem toDomainItem() {
            List<CreditItem> mappedCredits = credits == null ? List.of() : credits.stream()
                    .map(CreditPayload::toDomainItem)
                    .toList();

            return new EpisodeItem(
                    id,
                    episodeNumber,
                    title,
                    synopsis,
                    durationInMinutes,
                    releaseDate,
                    thumbnailUrl,
                    mappedCredits
            );
        }
    }

    public record CreditPayload(
            String id,
            String personId,
            String personName,
            String role,
            String characterName,
            Integer displayOrder
    ) {
        public CreditItem toDomainItem() {
            return new CreditItem(
                    id,
                    personId,
                    personName,
                    role,
                    characterName,
                    displayOrder
            );
        }
    }
}
