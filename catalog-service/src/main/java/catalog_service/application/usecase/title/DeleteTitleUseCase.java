package catalog_service.application.usecase.title;

import catalog_service.application.port.*;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;

import java.util.UUID;

public class DeleteTitleUseCase {

    private final TitleRepositoryPort titleRepository;
    private final OutboxPort outboxPort;
    private final TitleCachePort titleCache;
    private final IdGeneratorPort idGenerator;
    private final AuthenticatedUserPort authenticatedUser;

    public DeleteTitleUseCase(TitleRepositoryPort titleRepository,
                              OutboxPort outboxPort,
                              TitleCachePort titleCache,
                              IdGeneratorPort idGenerator,
                              AuthenticatedUserPort authenticatedUser) {
        this.titleRepository = titleRepository;
        this.outboxPort = outboxPort;
        this.titleCache = titleCache;
        this.idGenerator = idGenerator;
        this.authenticatedUser = authenticatedUser;
    }

    public void execute(UUID id) {
        Title title = titleRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        String actorId = authenticatedUser.currentUserId().orElse("SYSTEM");
        title.delete(actorId, idGenerator::generate);

        titleRepository.save(title);
        outboxPort.saveEvents(title.pullDomainEvents());
        titleCache.evict(id);
    }
}