package catalog_service.application.usecase.season;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.TitleCachePort;
import catalog_service.application.port.TitleRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import java.time.LocalDate;
import java.util.UUID;

public class AddSeasonUseCase {

    public record Command(UUID titleId, int seasonNumber, String title,
                          LocalDate releaseDate, String posterUrl) {
    }

    private final TitleRepositoryPort titleRepository;
    private final TitleCachePort titleCache;
    private final IdGeneratorPort idGenerator;

    public AddSeasonUseCase(TitleRepositoryPort titleRepository, TitleCachePort titleCache, IdGeneratorPort idGenerator) {
        this.titleRepository = titleRepository;
        this.titleCache = titleCache;
        this.idGenerator = idGenerator;
    }

    public Season execute(Command cmd) {
        Title title = titleRepository.findActiveById(cmd.titleId())
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        Season season = Season.create(
                idGenerator.generate(),
                cmd.seasonNumber(),
                cmd.title(),
                cmd.releaseDate(),
                cmd.posterUrl()
        );

        title.addSeason(season);
        titleRepository.save(title);
        titleCache.evict(title.getId());

        return season;
    }
}
