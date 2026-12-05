package search.dto.response;

import java.util.List;

public record SearchPageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> SearchPageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        return new SearchPageResponse<>(content, page, size, totalElements, totalPages);
    }
}
