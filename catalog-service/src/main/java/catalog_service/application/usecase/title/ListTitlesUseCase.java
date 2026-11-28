package catalog_service.application.usecase.title;

import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Title;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;

public class ListTitlesUseCase {

    private final TitleRepositoryPort titleRepository;

    public ListTitlesUseCase(TitleRepositoryPort titleRepository) {
        this.titleRepository = titleRepository;
    }

    public PageResult<Title> execute(MediaType type, MediaStatus status, String genreSlug,
                                     String search, PageQuery query) {
        return titleRepository.findAllActive(type, status, genreSlug, search, query);
    }
}
