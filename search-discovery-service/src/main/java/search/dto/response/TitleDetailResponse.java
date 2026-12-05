package search.dto.response;

import search.model.CreditItem;
import search.model.GenreItem;
import search.model.SeasonItem;
import search.model.TitleType;

import java.time.LocalDate;
import java.util.List;

public record TitleDetailResponse(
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
        List<GenreItem> genres,
        List<SeasonItem> seasons,
        List<CreditItem> credits,
        Double averageRating,
        Long totalVotes,
        Double averageRatingRecent,
        Long searchPopularityCount
) {
}
