package catalog_service.application.usecase.season;

import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import java.util.UUID;

public class DeleteSeasonUseCase {

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;

    public DeleteSeasonUseCase(TitleRepositoryPort titleRepository, TitleCachePort titleCache) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
    }

    public void execute(UUID titleId, UUID seasonId) {
        Title title = titleRepository.findActiveById(titleId)
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        title.removeSeason(seasonId);
        titleRepository.save(title);
        titleCache.evict(titleId);
    }
}
