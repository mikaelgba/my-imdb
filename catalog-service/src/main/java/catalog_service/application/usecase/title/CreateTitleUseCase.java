package catalog_service.application.usecase.title;

import catalog_service.application.port.*;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.shared.CreditResolver.CreditInput;
import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CreateTitleUseCase {

    public record Command(
            String originalTitle,
            String localizedTitle,
            String synopsis,
            MediaType type,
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
    private final CreditResolver creditResolver;
    private final IdGeneratorPort idGenerator;
    private final AuthenticatedUserPort authenticatedUser;

    public CreateTitleUseCase(TitleRepositoryPort titleRepository,
                              GenreRepositoryPort genreRepository,
                              OutboxPort outboxPort,
                              CreditResolver creditResolver,
                              IdGeneratorPort idGenerator,
                              AuthenticatedUserPort authenticatedUser) {
        this.titleRepository = titleRepository;
        this.genreRepository = genreRepository;
        this.outboxPort = outboxPort;
        this.creditResolver = creditResolver;
        this.idGenerator = idGenerator;
        this.authenticatedUser = authenticatedUser;
    }

    public Title execute(Command cmd) {
        Set<Genre> genres = resolveGenres(cmd.genreIds());
        List<Credit> credits = creditResolver.resolve(cmd.credits());
        Duration duration = cmd.durationInMinutes() != null ? Duration.ofMinutes(cmd.durationInMinutes()) : null;
        String actorId = authenticatedUser.currentUserId().orElse("SYSTEM");

        Title title = Title.create(
                idGenerator.generate(),
                cmd.originalTitle(),
                cmd.localizedTitle(),
                cmd.synopsis(),
                cmd.type(),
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

        Title saved = titleRepository.save(title);
        outboxPort.saveEvents(title.pullDomainEvents());

        return saved;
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
