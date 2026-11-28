package catalog_service.infrastructure.adapter.in.web.dto.genre;

import catalog_service.domain.vo.Genre;
import java.util.UUID;

public record GenreResponse(UUID id, String name, String slug) {
    public static GenreResponse from(Genre genre) {
        return new GenreResponse(genre.id(), genre.name(), genre.slug());
    }
}