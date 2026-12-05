package search.model;

import java.time.LocalDate;
import java.util.List;

public record EpisodeItem(
        String id,
        Integer episodeNumber,
        String title,
        String synopsis,
        Integer durationInMinutes,
        LocalDate releaseDate,
        String thumbnailUrl,
        List<CreditItem> credits
) {
    public EpisodeItem {
        credits = credits != null ? List.copyOf(credits) : List.of();
    }
}