package catalog_service.application.usecase.episode;

import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.shared.CreditResolver.CreditInput;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;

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
    private final CreditResolver creditResolver;

    public UpdateEpisodeUseCase(TitleRepositoryPort titleRepository,
                                TitleCachePort titleCache,
                                CreditResolver creditResolver) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
        this.creditResolver = creditResolver;
    }

    public Episode execute(Command cmd) {
        Title title = titleRepository.findActiveById(cmd.titleId())
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        List<Credit> credits = creditResolver.resolve(cmd.credits());

        Episode updatedEpisode = title.updateEpisodeInSeason(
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

        titleRepository.save(title);
        titleCache.evict(title.getId());

        return updatedEpisode;
    }
}
