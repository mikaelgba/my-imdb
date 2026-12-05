package catalog_service.application.usecase.season;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.OutboxPort;
import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.event.TitleSnapshotPayload;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import java.util.UUID;
import java.time.Instant;
import java.util.List;

public class DeleteSeasonUseCase {

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;
    private final OutboxPort outboxPort;
    private final IdGeneratorPort idGenerator;

    public DeleteSeasonUseCase(TitleRepositoryPort titleRepository,
                               TitleCachePort titleCache,
                               OutboxPort outboxPort,
                               IdGeneratorPort idGenerator) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
        this.outboxPort = outboxPort;
        this.idGenerator = idGenerator;
    }

    public void execute(UUID titleId, UUID seasonId) {
        Title title = titleRepository.findActiveById(titleId)
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        title.removeSeason(seasonId);

        Title saved = titleRepository.save(title);
        outboxPort.saveEvents(List.of(
                new TitleUpdatedEvent(idGenerator.generate(), TitleSnapshotPayload.from(saved), Instant.now())
        ));
        titleCache.evict(titleId);
    }
}
