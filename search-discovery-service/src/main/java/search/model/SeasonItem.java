package search.model;

import java.time.LocalDate;
import java.util.List;

public record SeasonItem(
        String id,
        Integer seasonNumber,
        String title,
        LocalDate releaseDate,
        String posterUrl,
        List<EpisodeItem> episodes
) {
    public SeasonItem {
        episodes = episodes != null ? List.copyOf(episodes) : List.of();
    }
}
