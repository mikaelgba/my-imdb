package catalog_service.application.usecase.episode;

import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import java.util.UUID;

public class DeleteEpisodeUseCase {

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;

    public DeleteEpisodeUseCase(TitleRepositoryPort titleRepository, TitleCachePort titleCache) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
    }

    public void execute(UUID titleId, UUID seasonId, UUID episodeId) {
        Title title = titleRepository.findActiveById(titleId)
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        title.removeEpisode(seasonId, episodeId);
        titleRepository.save(title);
        titleCache.evict(titleId);
    }
}
