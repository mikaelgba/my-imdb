package catalog_service.application.usecase.title;

import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import java.util.UUID;

public class GetTitleByIdUseCase {

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;

    public GetTitleByIdUseCase(TitleRepositoryPort titleRepository, TitleCachePort titleCache) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
    }

    public Title execute(UUID id) {
        return titleCache.get(id)
                .orElseGet(() -> {
                    Title title = titleRepository.findActiveById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));
                    titleCache.put(title);
                    return title;
                });
    }
}
