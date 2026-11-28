package catalog_service.application.usecase.episode;

import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Title;

import java.util.UUID;

public class GetEpisodeByIdUseCase {
    private final TitleRepositoryPort titleRepository;

    public GetEpisodeByIdUseCase(TitleRepositoryPort titleRepository) {
        this.titleRepository = titleRepository;
    }

    public Episode execute(UUID titleId, UUID seasonId, UUID episodeId) {
        Title title = titleRepository.findActiveById(titleId)
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));
        return title.findActiveSeason(seasonId).findActiveEpisode(episodeId);
    }
}
