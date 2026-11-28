package catalog_service.infrastructure.adapter.in.web.dto.Episode;

import catalog_service.domain.model.Episode;
import catalog_service.infrastructure.adapter.in.web.dto.Credit.CreditResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record EpisodeResponse(
        UUID id,
        int episodeNumber,
        String title,
        String synopsis,
        int durationInMinutes,
        String formattedDuration,
        LocalDate releaseDate,
        String thumbnailUrl,
        List<CreditResponse> credits
) {
    public static EpisodeResponse from(Episode ep) {
        return new EpisodeResponse(
                ep.getId(),
                ep.getEpisodeNumber(),
                ep.getTitle(),
                ep.getSynopsis(),
                ep.getDuration().minutes(),
                ep.getDuration().formatted(),
                ep.getReleaseDate(),
                ep.getThumbnailUrl(),
                ep.getCredits().stream().map(CreditResponse::from).toList()
        );
    }
}