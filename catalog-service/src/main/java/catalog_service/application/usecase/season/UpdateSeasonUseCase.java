package catalog_service.application.usecase.season;

import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;

import java.time.LocalDate;
import java.util.UUID;

public class UpdateSeasonUseCase {

    public record Command(UUID titleId, UUID seasonId, int seasonNumber, String title, LocalDate releaseDate, String posterUrl) {}

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;

    public UpdateSeasonUseCase(TitleRepositoryPort titleRepository, TitleCachePort titleCache) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
    }

    public Season execute(Command cmd) {
        Title title = titleRepository.findActiveById(cmd.titleId())
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        title.updateSeason(cmd.seasonId(), cmd.seasonNumber(), cmd.title(), cmd.releaseDate(), cmd.posterUrl());
        titleRepository.save(title);
        titleCache.evict(title.getId());

        return title.findActiveSeason(cmd.seasonId());
    }
}
