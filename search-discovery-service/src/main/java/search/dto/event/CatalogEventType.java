package search.dto.event;

import java.util.Arrays;
import java.util.Optional;

public enum CatalogEventType {
    TITLE_CREATED,
    TITLE_UPDATED,
    TITLE_DELETED;

    public static Optional<CatalogEventType> fromHeader(String rawHeader) {
        if (rawHeader == null || rawHeader.isBlank()) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(rawHeader.trim()))
                .findFirst();
    }

}
