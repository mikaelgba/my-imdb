package catalog_service.application.port;

import catalog_service.domain.vo.Genre;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface GenreRepositoryPort {

    Genre save(Genre genre);

    Optional<Genre> findById(UUID id);

    boolean existsBySlug(String slug);

    List<Genre> findAllByIds(Set<UUID> ids);

    List<Genre> findAll();

    boolean isUsedInTitles(UUID genreId);

    void deleteById(UUID id);
}