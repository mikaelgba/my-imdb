package catalog_service.usecase;

import catalog_service.application.port.*;
import catalog_service.application.usecase.episode.AddEpisodeUseCase;
import catalog_service.application.usecase.episode.DeleteEpisodeUseCase;
import catalog_service.application.usecase.episode.UpdateEpisodeUseCase;
import catalog_service.application.usecase.season.AddSeasonUseCase;
import catalog_service.application.usecase.season.UpdateSeasonUseCase;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonAndEpisodeUseCasesTest {

    @Mock
    private TitleRepositoryPort titleRepository;
    @Mock
    private TitleCachePort titleCache;
    @Mock
    private OutboxPort outboxPort;
    @Mock
    private CreditResolver creditResolver;
    @Mock
    private IdGeneratorPort idGenerator;

    @InjectMocks
    private AddSeasonUseCase addSeasonUseCase;
    @InjectMocks
    private AddEpisodeUseCase addEpisodeUseCase;
    @InjectMocks
    private DeleteEpisodeUseCase deleteEpisodeUseCase;

    private Title newSeries(UUID id) {
        return Title.create(id, "Jujutsu Kaisen", null, null, MediaType.ANIME, MediaStatus.ONGOING, AgeRating.AGE_16, null, null, null, null, Set.of(Genre.create(UUID.randomUUID(), "Ação")), List.of(), "creator-jwt-01", UUID::randomUUID);
    }

    @Test
    @DisplayName("AddSeason: deve adicionar temporada, publicar snapshot no Outbox e invalidar cache Redis")
    void shouldAddSeasonAndEvictTitleCache() {
        UUID titleId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Title anime = newSeries(titleId);

        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(anime));
        when(titleRepository.save(any(Title.class))).thenAnswer(inv -> inv.getArgument(0));
        when(idGenerator.generate()).thenReturn(seasonId, UUID.randomUUID());

        Season created = addSeasonUseCase.execute(new AddSeasonUseCase.Command(titleId, 1, "Temporada 1", LocalDate.now(), null));

        assertEquals(seasonId, created.getId());
        assertEquals(1, anime.getSeasons().size());
        verify(outboxPort).saveEvents(argThat(list -> list.size() == 1 && list.getFirst() instanceof TitleUpdatedEvent));
        verify(titleCache).evict(titleId);
    }

    @Test
    @DisplayName("AddEpisode & DeleteEpisode: deve gerenciar episódio, publicar snapshot no Outbox e invalidar cache")
    void shouldAddAndDeleteEpisodeAndEvictTitleCache() {
        UUID titleId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID episodeId = UUID.randomUUID();

        Title anime = newSeries(titleId);
        anime.addSeason(Season.create(seasonId, 1, "Temporada 1", null, null));

        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(anime));
        when(titleRepository.save(any(Title.class))).thenAnswer(inv -> inv.getArgument(0));
        when(creditResolver.resolve(any())).thenReturn(List.of());
        when(idGenerator.generate()).thenReturn(episodeId, UUID.randomUUID(), UUID.randomUUID());

        Episode created = addEpisodeUseCase.execute(new AddEpisodeUseCase.Command(titleId, seasonId, 1, "Ryomen Sukuna", "Sinopse", 24, null, null, List.of()));

        assertEquals(episodeId, created.getId());
        assertEquals(24, anime.effectiveDurationInMinutes());
        verify(titleCache, times(1)).evict(titleId);

        deleteEpisodeUseCase.execute(titleId, seasonId, episodeId);

        assertTrue(created.isDeleted());
        assertNull(anime.effectiveDurationInMinutes());
        verify(outboxPort, times(2)).saveEvents(any());
        verify(titleCache, times(2)).evict(titleId);
    }

    @Test
    @DisplayName("UpdateSeason & UpdateEpisode: deve atualizar, publicar no Outbox e invalidar cache Redis")
    void shouldUpdateSeasonAndEpisodeAndEvictCache() {
        UUID titleId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID episodeId = UUID.randomUUID();

        Title anime = newSeries(titleId);
        Season s1 = Season.create(seasonId, 1, "Temporada 1", null, null);
        Episode ep1 = Episode.create(episodeId, 1, "Ep 1", null, Duration.ofMinutes(24), null, null, List.of());
        s1.addEpisode(ep1);
        anime.addSeason(s1);

        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(anime));
        when(titleRepository.save(any(Title.class))).thenAnswer(inv -> inv.getArgument(0));
        when(creditResolver.resolve(any())).thenReturn(List.of());
        when(idGenerator.generate()).thenReturn(UUID.randomUUID());

        UpdateSeasonUseCase updateSeason = new UpdateSeasonUseCase(titleRepository, titleCache, outboxPort, idGenerator);
        updateSeason.execute(new UpdateSeasonUseCase.Command(titleId, seasonId, 1, "Arco Shibuya", null, null));

        UpdateEpisodeUseCase updateEpisode = new UpdateEpisodeUseCase(titleRepository, titleCache, outboxPort, creditResolver, idGenerator);
        updateEpisode.execute(new UpdateEpisodeUseCase.Command(titleId, seasonId, episodeId, 1, "Ep 1 Atualizado", "Nova sinopse", 25, null, null, List.of()));

        assertEquals("Arco Shibuya", s1.getTitle());
        assertEquals(25, anime.effectiveDurationInMinutes());
        verify(outboxPort, times(2)).saveEvents(any());
        verify(titleCache, times(2)).evict(titleId);
    }

    @Test
    @DisplayName("AddSeason: deve falhar quando título não existir ou for um MOVIE")
    void shouldFailAddSeasonWhenTitleMissingOrIsMovie() {
        UUID missingId = UUID.randomUUID();
        when(titleRepository.findActiveById(missingId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> addSeasonUseCase.execute(new AddSeasonUseCase.Command(missingId, 1, "S1", null, null)));

        UUID movieId = UUID.randomUUID();
        Title movie = Title.create(movieId, "Filme", null, null, MediaType.MOVIE, MediaStatus.FINISHED, AgeRating.L, Duration.ofMinutes(120), null, null, null, Set.of(Genre.create(UUID.randomUUID(), "Ação")), List.of(), "creator-jwt-01", UUID::randomUUID);
        when(titleRepository.findActiveById(movieId)).thenReturn(Optional.of(movie));

        assertThrows(DomainException.class, () -> addSeasonUseCase.execute(new AddSeasonUseCase.Command(movieId, 1, "S1", null, null)));
        verify(titleRepository, never()).save(any());
        verifyNoInteractions(outboxPort, titleCache);
    }

    @Test
    @DisplayName("AddEpisode: deve falhar se temporada não existir ou se alguma pessoa nos créditos não for encontrada")
    void shouldFailAddEpisodeWhenSeasonOrCreditPersonIsMissing() {
        UUID titleId = UUID.randomUUID();
        UUID missingSeasonId = UUID.randomUUID();
        Title anime = newSeries(titleId);

        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(anime));
        when(creditResolver.resolve(any())).thenReturn(List.of());
        when(idGenerator.generate()).thenReturn(UUID.randomUUID());

        assertThrows(ResourceNotFoundException.class, () -> addEpisodeUseCase.execute(new AddEpisodeUseCase.Command(titleId, missingSeasonId, 1, "Ep 1", null, 24, null, null, List.of())));

        when(creditResolver.resolve(any())).thenThrow(new ResourceNotFoundException("Pessoa não encontrada."));
        assertThrows(ResourceNotFoundException.class, () -> addEpisodeUseCase.execute(new AddEpisodeUseCase.Command(titleId, missingSeasonId, 1, "Ep 1", null, 24, null, null, List.of())));
        verify(titleRepository, never()).save(any());
        verifyNoInteractions(outboxPort, titleCache);
    }
}
