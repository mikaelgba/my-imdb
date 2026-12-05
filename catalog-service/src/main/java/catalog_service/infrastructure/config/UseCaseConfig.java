package catalog_service.infrastructure.config;

import catalog_service.application.port.*;
import catalog_service.application.usecase.episode.AddEpisodeUseCase;
import catalog_service.application.usecase.episode.DeleteEpisodeUseCase;
import catalog_service.application.usecase.episode.GetEpisodeByIdUseCase;
import catalog_service.application.usecase.episode.UpdateEpisodeUseCase;
import catalog_service.application.usecase.genre.CreateGenreUseCase;
import catalog_service.application.usecase.genre.DeleteGenreUseCase;
import catalog_service.application.usecase.genre.ListGenresUseCase;
import catalog_service.application.usecase.genre.UpdateGenreUseCase;
import catalog_service.application.usecase.person.*;
import catalog_service.application.usecase.season.AddSeasonUseCase;
import catalog_service.application.usecase.season.DeleteSeasonUseCase;
import catalog_service.application.usecase.season.GetSeasonByIdUseCase;
import catalog_service.application.usecase.season.UpdateSeasonUseCase;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.title.*;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Person;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Genre;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreditResolver creditResolver(PersonRepositoryPort personRepository, IdGeneratorPort idGenerator) {
        return new CreditResolver(personRepository, idGenerator);
    }

    // --- Genre Use Cases ---
    @Bean
    public CreateGenreUseCase createGenreUseCase(GenreRepositoryPort repo, IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new CreateGenreUseCase(repo, idGen) {
            @Override
            public Genre execute(String name) {
                return tx.execute(() -> super.execute(name));
            }
        };
    }

    @Bean
    public UpdateGenreUseCase updateGenreUseCase(GenreRepositoryPort repo, TransactionalExecutor tx) {
        return new UpdateGenreUseCase(repo) {
            @Override
            public Genre execute(java.util.UUID id, String newName) {
                return tx.execute(() -> super.execute(id, newName));
            }
        };
    }

    @Bean
    public ListGenresUseCase listGenresUseCase(GenreRepositoryPort repo) {
        return new ListGenresUseCase(repo);
    }

    @Bean
    public DeleteGenreUseCase deleteGenreUseCase(GenreRepositoryPort repo, TransactionalExecutor tx) {
        return new DeleteGenreUseCase(repo) {
            @Override
            public void execute(java.util.UUID id) {
                tx.executeVoid(() -> super.execute(id));
            }
        };
    }

    // --- Person Use Cases ---
    @Bean
    public CreatePersonUseCase createPersonUseCase(PersonRepositoryPort repo, IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new CreatePersonUseCase(repo, idGen) {
            @Override
            public Person execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public UpdatePersonUseCase updatePersonUseCase(PersonRepositoryPort repo, TransactionalExecutor tx) {
        return new UpdatePersonUseCase(repo) {
            @Override
            public Person execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public GetPersonByIdUseCase getPersonByIdUseCase(PersonRepositoryPort repo) {
        return new GetPersonByIdUseCase(repo);
    }

    @Bean
    public ListPeopleUseCase listPeopleUseCase(PersonRepositoryPort repo) {
        return new ListPeopleUseCase(repo);
    }

    @Bean
    public DeletePersonUseCase deletePersonUseCase(PersonRepositoryPort repo, TransactionalExecutor tx) {
        return new DeletePersonUseCase(repo) {
            @Override
            public void execute(java.util.UUID id) {
                tx.executeVoid(() -> super.execute(id));
            }
        };
    }

    // --- Title Use Cases (Escritas envolvidas em Transação + Outbox!) ---
    @Bean
    public CreateTitleUseCase createTitleUseCase(TitleRepositoryPort titleRepo, GenreRepositoryPort genreRepo,
                                                 OutboxPort outboxPort, CreditResolver creditResolver,
                                                 IdGeneratorPort idGen, AuthenticatedUserPort authUser,
                                                 TransactionalExecutor tx) {
        return new CreateTitleUseCase(titleRepo, genreRepo, outboxPort, creditResolver, idGen, authUser) {
            @Override
            public Title execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public UpdateTitleUseCase updateTitleUseCase(TitleRepositoryPort titleRepo, GenreRepositoryPort genreRepo,
                                                 OutboxPort outboxPort, TitleCachePort cachePort,
                                                 CreditResolver creditResolver, IdGeneratorPort idGen,
                                                 AuthenticatedUserPort authUser, TransactionalExecutor tx) {
        return new UpdateTitleUseCase(titleRepo, genreRepo, outboxPort, cachePort, creditResolver, idGen, authUser) {
            @Override
            public Title execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public DeleteTitleUseCase deleteTitleUseCase(TitleRepositoryPort titleRepo, OutboxPort outboxPort,
                                                 TitleCachePort cachePort, IdGeneratorPort idGen,
                                                 AuthenticatedUserPort authUser, TransactionalExecutor tx) {
        return new DeleteTitleUseCase(titleRepo, outboxPort, cachePort, idGen, authUser) {
            @Override
            public void execute(java.util.UUID id) {
                tx.executeVoid(() -> super.execute(id));
            }
        };
    }

    @Bean
    public GetTitleByIdUseCase getTitleByIdUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort) {
        return new GetTitleByIdUseCase(titleRepo, cachePort);
    }

    @Bean
    public ListTitlesUseCase listTitlesUseCase(TitleRepositoryPort titleRepo) {
        return new ListTitlesUseCase(titleRepo);
    }

    // --- Season Use Cases ---
    @Bean
    public AddSeasonUseCase addSeasonUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort,
                                             OutboxPort outboxPort, IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new AddSeasonUseCase(titleRepo, cachePort, outboxPort, idGen) {
            @Override
            public Season execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public UpdateSeasonUseCase updateSeasonUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort,
                                                   OutboxPort outboxPort, IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new UpdateSeasonUseCase(titleRepo, cachePort, outboxPort, idGen) {
            @Override
            public Season execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public GetSeasonByIdUseCase getSeasonByIdUseCase(TitleRepositoryPort titleRepo) {
        return new GetSeasonByIdUseCase(titleRepo);
    }

    @Bean
    public DeleteSeasonUseCase deleteSeasonUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort,
                                                   OutboxPort outboxPort, IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new DeleteSeasonUseCase(titleRepo, cachePort, outboxPort, idGen) {
            @Override
            public void execute(UUID titleId, UUID seasonId) {
                tx.executeVoid(() -> super.execute(titleId, seasonId));
            }
        };
    }

    // --- Episode Use Cases ---
    @Bean
    public AddEpisodeUseCase addEpisodeUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort,
                                               OutboxPort outboxPort, CreditResolver creditResolver,
                                               IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new AddEpisodeUseCase(titleRepo, cachePort, outboxPort, creditResolver, idGen) {
            @Override
            public Episode execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public UpdateEpisodeUseCase updateEpisodeUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort,
                                                     OutboxPort outboxPort, CreditResolver creditResolver,
                                                     IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new UpdateEpisodeUseCase(titleRepo, cachePort, outboxPort, creditResolver, idGen) {
            @Override
            public Episode execute(Command cmd) {
                return tx.execute(() -> super.execute(cmd));
            }
        };
    }

    @Bean
    public GetEpisodeByIdUseCase getEpisodeByIdUseCase(TitleRepositoryPort titleRepo) {
        return new GetEpisodeByIdUseCase(titleRepo);
    }

    @Bean
    public DeleteEpisodeUseCase deleteEpisodeUseCase(TitleRepositoryPort titleRepo, TitleCachePort cachePort,
                                                     OutboxPort outboxPort, IdGeneratorPort idGen, TransactionalExecutor tx) {
        return new DeleteEpisodeUseCase(titleRepo, cachePort, outboxPort, idGen) {
            @Override
            public void execute(UUID titleId, UUID seasonId, UUID episodeId) {
                tx.executeVoid(() -> super.execute(titleId, seasonId, episodeId));
            }
        };
    }
}
