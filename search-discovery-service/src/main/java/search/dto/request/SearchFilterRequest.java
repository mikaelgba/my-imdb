package search.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import search.model.TitleType;

public record SearchFilterRequest(
        String query,
        TitleType type,
        String genreSlug,
        String ageRating,
        Integer releaseYearFrom,
        Integer releaseYearTo,
        SortBy sortBy,
        @Min(0) Integer page,
        @Min(1) @Max(50) Integer size
) {
    public SearchFilterRequest {
        sortBy = sortBy != null ? sortBy : SortBy.RELEVANCE;
        page = page != null && page >= 0 ? page : 0;
        size = size != null && size > 0 ? Math.min(size, 50) : 20;
    }

    public enum SortBy {
        RELEVANCE,
        POPULARITY,
        RATING,
        RELEASE_DATE_DESC
    }
}
