package catalog_service.application.usecase.season;

import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import java.util.UUID;

public class GetSeasonByIdUseCase {
    private final TitleRepositoryPort titleRepository;

    public GetSeasonByIdUseCase(TitleRepositoryPort titleRepository) {
        this.titleRepository = titleRepository;
    }

    public Season execute(UUID titleId, UUID seasonId) {
        Title title = titleRepository.findActiveById(titleId)
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));
        return title.findActiveSeason(seasonId);
    }
}
