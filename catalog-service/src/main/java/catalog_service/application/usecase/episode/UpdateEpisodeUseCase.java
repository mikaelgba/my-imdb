package catalog_service.application.usecase.episode;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.OutboxPort;
import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.shared.CreditResolver.CreditInput;
import catalog_service.domain.event.TitleSnapshotPayload;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class UpdateEpisodeUseCase {

    public record Command(
            UUID titleId,
            UUID seasonId,
            UUID episodeId,
            int episodeNumber,
            String title,
            String synopsis,
            int durationInMinutes,
            LocalDate releaseDate,
            String thumbnailUrl,
            List<CreditInput> credits
    ) {}

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;
    private final OutboxPort outboxPort;
    private final CreditResolver creditResolver;
    private final IdGeneratorPort idGenerator;

    public UpdateEpisodeUseCase(TitleRepositoryPort titleRepository,
                                TitleCachePort titleCache,
                                OutboxPort outboxPort,
                                CreditResolver creditResolver,
                                IdGeneratorPort idGenerator) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
        this.outboxPort = outboxPort;
        this.creditResolver = creditResolver;
        this.idGenerator = idGenerator;
    }

    public Episode execute(Command cmd) {
        Title title = titleRepository.findActiveById(cmd.titleId())
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        List<Credit> credits = creditResolver.resolve(cmd.credits());
        title.updateEpisodeInSeason(
                cmd.seasonId(),
                cmd.episodeId(),
                cmd.episodeNumber(),
                cmd.title(),
                cmd.synopsis(),
                Duration.ofMinutes(cmd.durationInMinutes()),
                cmd.releaseDate(),
                cmd.thumbnailUrl(),
                credits
        );

        Title saved = titleRepository.save(title);
        outboxPort.saveEvents(List.of(
                new TitleUpdatedEvent(idGenerator.generate(), TitleSnapshotPayload.from(saved), Instant.now())
        ));
        titleCache.evict(cmd.titleId());

        return saved.findActiveSeason(cmd.seasonId()).findActiveEpisode(cmd.episodeId());
    }
}
