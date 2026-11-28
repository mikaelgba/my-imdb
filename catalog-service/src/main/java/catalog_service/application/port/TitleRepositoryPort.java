package catalog_service.application.port;

import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Title;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;
import java.util.Optional;
import java.util.UUID;

public interface TitleRepositoryPort {

    Title save(Title title);

    Optional<Title> findActiveById(UUID id);

    PageResult<Title> findAllActive(MediaType type, MediaStatus status, String genreSlug,
                                    String search, PageQuery query);
}
