package catalog_service.application.usecase.season;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.OutboxPort;
import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.event.TitleSnapshotPayload;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import java.time.LocalDate;
import java.util.UUID;
import java.time.Instant;
import java.util.List;

public class AddSeasonUseCase {

    public record Command(UUID titleId, int seasonNumber, String title, LocalDate releaseDate, String posterUrl) {}

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;
    private final OutboxPort outboxPort;
    private final IdGeneratorPort idGenerator;

    public AddSeasonUseCase(TitleRepositoryPort titleRepository,
                            TitleCachePort titleCache,
                            OutboxPort outboxPort,
                            IdGeneratorPort idGenerator) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
        this.outboxPort = outboxPort;
        this.idGenerator = idGenerator;
    }

    public Season execute(Command cmd) {
        Title title = titleRepository.findActiveById(cmd.titleId())
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        Season season = Season.create(
                idGenerator.generate(), cmd.seasonNumber(), cmd.title(), cmd.releaseDate(), cmd.posterUrl()
        );
        title.addSeason(season);

        Title saved = titleRepository.save(title);
        outboxPort.saveEvents(List.of(
                new TitleUpdatedEvent(idGenerator.generate(), TitleSnapshotPayload.from(saved), Instant.now())
        ));
        titleCache.evict(cmd.titleId());

        return season;
    }
}
