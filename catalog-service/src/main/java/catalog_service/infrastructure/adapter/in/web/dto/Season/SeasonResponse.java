package catalog_service.infrastructure.adapter.in.web.dto.Season;

import catalog_service.domain.model.Season;
import catalog_service.infrastructure.adapter.in.web.dto.Episode.EpisodeResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record SeasonResponse(
        UUID id,
        int seasonNumber,
        String title,
        LocalDate releaseDate,
        String posterUrl,
        int totalDurationInMinutes,
        List<EpisodeResponse> episodes
) {
    public static SeasonResponse from(Season s) {
        return new SeasonResponse(
                s.getId(),
                s.getSeasonNumber(),
                s.getTitle(),
                s.getReleaseDate(),
                s.getPosterUrl(),
                s.totalDurationInMinutes(),
                s.getEpisodes().stream()
                        .filter(e -> !e.isDeleted())
                        .map(EpisodeResponse::from)
                        .toList()
        );
    }
}
