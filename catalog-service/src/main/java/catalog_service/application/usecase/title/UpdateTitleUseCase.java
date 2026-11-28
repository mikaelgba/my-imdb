package catalog_service.application.usecase.title;

import catalog_service.application.port.*;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.shared.CreditResolver.CreditInput;
import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Genre;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Credit;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class UpdateTitleUseCase {

    public record Command(
            UUID id,
            String originalTitle,
            String localizedTitle,
            String synopsis,
            MediaStatus status,
            AgeRating ageRating,
            Integer durationInMinutes,
            LocalDate releaseDate,
            String posterUrl,
            String bannerUrl,
            Set<UUID> genreIds,
            List<CreditInput> credits
    ) {}

    private final TitleRepositoryPort titleRepository;
    private final GenreRepositoryPort genreRepository;
    private final OutboxPort outboxPort;
    private final TitleCachePort titleCache;
    private final CreditResolver creditResolver;
    private final IdGeneratorPort idGenerator;
    private final AuthenticatedUserPort authenticatedUser;

    public UpdateTitleUseCase(TitleRepositoryPort titleRepository,
                              GenreRepositoryPort genreRepository,
                              OutboxPort outboxPort,
                              TitleCachePort titleCache,
                              CreditResolver creditResolver,
                              IdGeneratorPort idGenerator,
                              AuthenticatedUserPort authenticatedUser) {
        this.titleRepository = titleRepository;
        this.genreRepository = genreRepository;
        this.outboxPort = outboxPort;
        this.titleCache = titleCache;
        this.creditResolver = creditResolver;
        this.idGenerator = idGenerator;
        this.authenticatedUser = authenticatedUser;
    }

    public Title execute(Command cmd) {
        Title title = titleRepository.findActiveById(cmd.id())
                .orElseThrow(() -> new ResourceNotFoundException("Título não encontrado."));

        Set<Genre> genres = resolveGenres(cmd.genreIds());
        List<Credit> credits = creditResolver.resolve(cmd.credits());
        Duration duration = cmd.durationInMinutes() != null ? Duration.ofMinutes(cmd.durationInMinutes()) : null;
        String actorId = authenticatedUser.currentUserId().orElse("SYSTEM");

        title.update(
                cmd.originalTitle(),
                cmd.localizedTitle(),
                cmd.synopsis(),
                cmd.status(),
                cmd.ageRating(),
                duration,
                cmd.releaseDate(),
                cmd.posterUrl(),
                cmd.bannerUrl(),
                genres,
                credits,
                actorId,
                idGenerator::generate
        );

        Title updated = titleRepository.save(title);
        outboxPort.saveEvents(title.pullDomainEvents());
        titleCache.evict(updated.getId());

        return updated;
    }

    private Set<Genre> resolveGenres(Set<UUID> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) return Set.of();
        List<Genre> found = genreRepository.findAllByIds(genreIds);
        if (found.size() != genreIds.size()) {
            throw new ResourceNotFoundException("Um ou mais gêneros informados não foram encontrados.");
        }
        return new HashSet<>(found);
    }
}
