package catalog_service.domain;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.event.TitleCreatedEvent;
import catalog_service.domain.event.TitleDeletedEvent;
import catalog_service.domain.event.TitleSnapshotPayload;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TitleDomainTest {

    private static final String CREATOR_ID = "user-creator-01";
    private static final String EDITOR_ID = "user-editor-02";

    private final Genre documentary = Genre.create(UUID.randomUUID(), "Documentário");
    private final Genre sciFi = Genre.create(UUID.randomUUID(), "Ficção Científica");
    private final Genre drama = Genre.create(UUID.randomUUID(), "Drama");

    // --- CENÁRIOS DE CRIAÇÃO ---

    @Test
    @DisplayName("Title (MOVIE): deve criar filme com duração obrigatória, registrar createdBy e emitir TitleCreatedEvent")
    void shouldCreateMovieAndEmitCreatedEvent() {
        Title movie = Title.create(
                UUID.randomUUID(),
                "Oppenheimer",
                "Oppenheimer",
                "Drama biográfico e documentário histórico.",
                MediaType.MOVIE,
                MediaStatus.FINISHED,
                AgeRating.AGE_16,
                Duration.ofMinutes(180),
                LocalDate.of(2023, 7, 21),
                "https://cdn.com",
                "https://cdn.com",
                Set.of(drama, documentary),
                List.of(),
                CREATOR_ID,
                UUID::randomUUID
        );

        assertEquals(180, movie.effectiveDurationInMinutes());
        assertEquals(CREATOR_ID, movie.getCreatedBy());
        assertEquals(CREATOR_ID, movie.getUpdatedBy());

        var events = movie.pullDomainEvents();
        assertEquals(1, events.size());
        assertInstanceOf(TitleCreatedEvent.class, events.getFirst());

        TitleCreatedEvent createdEvent = (TitleCreatedEvent) events.getFirst();
        assertEquals(movie.getId(), createdEvent.titleId());
        var slugs = createdEvent.title().genres().stream()
                .map(TitleSnapshotPayload.GenrePayload::slug)
                .toList();
        assertTrue(slugs.containsAll(Set.of("drama", "documentario")));
        assertTrue(movie.pullDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("Title: deve rejeitar filme sem duração, título sem gênero ou campos obrigatórios nulos")
    void shouldRejectInvalidTitleCreation() {
        // Filme sem duração
        assertThrows(DomainException.class, () -> Title.create(
                UUID.randomUUID(), "Filme Sem Duração", null, null,
                MediaType.MOVIE, MediaStatus.FINISHED, AgeRating.L, null,
                null, null, null, Set.of(drama), List.of(), CREATOR_ID, UUID::randomUUID
        ));

        // Título sem nenhum gênero
        assertThrows(DomainException.class, () -> Title.create(
                UUID.randomUUID(), "Sem Gênero", null, null,
                MediaType.ANIME, MediaStatus.ONGOING, AgeRating.AGE_12, null,
                null, null, null, Set.of(), List.of(), CREATOR_ID, UUID::randomUUID
        ));

        // Título original em branco
        assertThrows(DomainException.class, () -> Title.create(
                UUID.randomUUID(), "   ", null, null,
                MediaType.SERIES, MediaStatus.ONGOING, AgeRating.AGE_14, null,
                null, null, null, Set.of(sciFi), List.of(), CREATOR_ID, UUID::randomUUID
        ));
    }

    // --- CENÁRIOS DE TEMPORADAS E EPISÓDIOS ---

    @Test
    @DisplayName("Title: deve bloquear adição de temporada em MOVIE")
    void shouldRejectSeasonInMovie() {
        Title movie = Title.create(
                UUID.randomUUID(), "Interstellar", null, null,
                MediaType.MOVIE, MediaStatus.FINISHED, AgeRating.AGE_10, Duration.ofMinutes(169),
                null, null, null, Set.of(sciFi), List.of(), CREATOR_ID, UUID::randomUUID
        );
        Season season = Season.create(UUID.randomUUID(), 1, "Temporada 1", null, null);

        assertThrows(DomainException.class, () -> movie.addSeason(season));
    }

    @Test
    @DisplayName("Title (ANIME/SERIES): deve gerenciar temporadas, episódios, calcular duração total e bloquear duplicidades")
    void shouldManageSeasonsAndEpisodesInAnime() {
        Title anime = Title.create(
                UUID.randomUUID(), "Fullmetal Alchemist: Brotherhood", null, null,
                MediaType.ANIME, MediaStatus.FINISHED, AgeRating.AGE_14, null,
                null, null, null, Set.of(drama), List.of(), CREATOR_ID, UUID::randomUUID
        );

        Season s1 = Season.create(UUID.randomUUID(), 1, "Parte 1", null, null);
        Season s1Duplicate = Season.create(UUID.randomUUID(), 1, "Parte 1 Duplicada", null, null);

        anime.addSeason(s1);
        assertThrows(DomainException.class, () -> anime.addSeason(s1Duplicate));

        Credit epDirector = new Credit(UUID.randomUUID(), UUID.randomUUID(), "Yasuhiro Irie", CreditRole.DIRECTOR, null, 0);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "Fullmetal Alchemist", null, Duration.ofMinutes(24), null, null, List.of(epDirector));
        Episode ep2 = Episode.create(UUID.randomUUID(), 2, "The First Day", null, Duration.ofMinutes(25), null, null, List.of());

        anime.addEpisodeToSeason(s1.getId(), ep1);
        anime.addEpisodeToSeason(s1.getId(), ep2);

        assertEquals(49, anime.effectiveDurationInMinutes());

        // Atualizar episódio via agregado raiz
        anime.updateEpisodeInSeason(
                s1.getId(), ep2.getId(), 2, "The First Day (Remaster)", "Sinopse",
                Duration.ofMinutes(26), null, null, List.of()
        );
        assertEquals(50, anime.effectiveDurationInMinutes());

        // Tentar atualizar episódio para número já existente (1) deve falhar
        assertThrows(DomainException.class, () ->
                anime.updateEpisodeInSeason(s1.getId(), ep2.getId(), 1, "Conflito", null, Duration.ofMinutes(24), null, null, List.of())
        );
    }

    @Test
    @DisplayName("Title: deve permitir reutilizar número de temporada após soft delete da temporada anterior")
    void shouldAllowReusingSeasonNumberAfterSoftDelete() {
        Title series = Title.create(
                UUID.randomUUID(), "Dark", null, null,
                MediaType.SERIES, MediaStatus.FINISHED, AgeRating.AGE_16, null,
                null, null, null, Set.of(sciFi), List.of(), CREATOR_ID, UUID::randomUUID
        );

        Season s1 = Season.create(UUID.randomUUID(), 1, "Ciclo 1", null, null);
        series.addSeason(s1);
        series.removeSeason(s1.getId());

        Season newS1 = Season.create(UUID.randomUUID(), 1, "Ciclo 1 Corrigido", null, null);
        assertDoesNotThrow(() -> series.addSeason(newS1));
        assertThrows(ResourceNotFoundException.class, () -> series.findActiveSeason(s1.getId()));
    }

    // --- CENÁRIOS DE EDIÇÃO, AUDITORIA E EXCLUSÃO ---

    @Test
    @DisplayName("Title: deve atualizar dados, manter createdBy, atualizar updatedBy e emitir TitleUpdatedEvent")
    void shouldUpdateTitleAndEmitUpdatedEvent() {
        Title series = Title.create(
                UUID.randomUUID(), "Our Planet", "Nosso Planeta", null,
                MediaType.SERIES, MediaStatus.ONGOING, AgeRating.L, null,
                null, null, null, Set.of(documentary), List.of(), CREATOR_ID, UUID::randomUUID
        );
        series.pullDomainEvents();

        series.update(
                "Our Planet", "Nosso Planeta (Completo)", "Série documental sobre natureza.",
                MediaStatus.FINISHED, AgeRating.L, null, LocalDate.of(2019, 4, 5),
                "https://cdn.com", null, Set.of(documentary), List.of(), EDITOR_ID, UUID::randomUUID
        );

        assertEquals(MediaStatus.FINISHED, series.getStatus());
        assertEquals(CREATOR_ID, series.getCreatedBy());
        assertEquals(EDITOR_ID, series.getUpdatedBy());

        var events = series.pullDomainEvents();
        assertEquals(1, events.size());
        assertInstanceOf(TitleUpdatedEvent.class, events.getFirst());
    }

    @Test
    @DisplayName("Title: excluir título deve aplicar soft delete em cascata, registrar updatedBy e emitir TitleDeletedEvent")
    void shouldCascadeSoftDeleteAndEmitDeletedEvent() {
        Title series = Title.create(
                UUID.randomUUID(), "Cosmos", null, null,
                MediaType.SERIES, MediaStatus.FINISHED, AgeRating.L, null,
                null, null, null, Set.of(documentary), List.of(), CREATOR_ID, UUID::randomUUID
        );
        Season s1 = Season.create(UUID.randomUUID(), 1, "S1", null, null);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "Standing Up in the Milky Way", null, Duration.ofMinutes(44), null, null, List.of());
        s1.addEpisode(ep1);
        series.addSeason(s1);
        series.pullDomainEvents();

        series.delete("admin-99", UUID::randomUUID);

        assertTrue(series.isDeleted());
        assertTrue(s1.isDeleted());
        assertTrue(ep1.isDeleted());
        assertEquals("admin-99", series.getUpdatedBy());
        assertInstanceOf(TitleDeletedEvent.class, series.pullDomainEvents().getFirst());
    }

    @Test
    @DisplayName("Title: reconstitute não deve emitir eventos de domínio")
    void shouldNotEmitDomainEventsWhenReconstituted() {
        Title reconstituted = Title.reconstitute(
                UUID.randomUUID(), "Breaking Bad", null, null,
                MediaType.SERIES, MediaStatus.FINISHED, AgeRating.AGE_18,
                null, LocalDate.of(2008, 1, 20), null, null,
                Set.of(drama), List.of(), List.of(),
                java.time.Instant.now(), java.time.Instant.now(), null,
                CREATOR_ID, EDITOR_ID
        );

        assertTrue(reconstituted.pullDomainEvents().isEmpty());
        assertEquals(CREATOR_ID, reconstituted.getCreatedBy());
        assertEquals(EDITOR_ID, reconstituted.getUpdatedBy());
    }

    @Test
    @DisplayName("Title: série/anime anunciado sem episódios deve retornar duração efetiva null")
    void shouldReturnNullEffectiveDurationWhenSeriesHasNoEpisodes() {
        Title upcomingAnime = Title.create(
                UUID.randomUUID(), "New Anime", null, null,
                MediaType.ANIME, MediaStatus.UPCOMING, AgeRating.AGE_12,
                null, null, null, null, Set.of(sciFi), List.of(), CREATOR_ID, UUID::randomUUID
        );

        assertNull(upcomingAnime.effectiveDurationInMinutes());
    }

    @Test
    @DisplayName("Title: deve atualizar temporada e bloquear conflito de número com outra temporada ativa")
    void shouldUpdateSeasonAndPreventSeasonNumberCollision() {
        Title series = Title.create(
                UUID.randomUUID(), "Stranger Things", null, null,
                MediaType.SERIES, MediaStatus.ONGOING, AgeRating.AGE_16,
                null, null, null, null, Set.of(sciFi), List.of(), CREATOR_ID, UUID::randomUUID
        );
        Season s1 = Season.create(UUID.randomUUID(), 1, "Season 1", null, null);
        Season s2 = Season.create(UUID.randomUUID(), 2, "Season 2", null, null);
        series.addSeason(s1);
        series.addSeason(s2);

        // Atualização válida
        series.updateSeason(s2.getId(), 2, "Stranger Things 2", LocalDate.of(2017, 10, 27), "https://cdn.com");
        assertEquals("Stranger Things 2", series.findActiveSeason(s2.getId()).getTitle());

        // Conflito: tentar mudar s2 para número 1 (já ocupado por s1)
        assertThrows(DomainException.class, () ->
                series.updateSeason(s2.getId(), 1, "Conflito", null, null)
        );
    }

    @Test
    @DisplayName("Title & Episode: coleções expostas pelos getters devem ser imutáveis")
    void shouldExposeUnmodifiableCollections() {
        Title series = Title.create(
                UUID.randomUUID(), "Attack on Titan", null, null,
                MediaType.ANIME, MediaStatus.FINISHED, AgeRating.AGE_18,
                null, null, null, null, Set.of(drama), List.of(), CREATOR_ID, UUID::randomUUID
        );
        Season s1 = Season.create(UUID.randomUUID(), 1, "S1", null, null);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "To You, in 2000 Years", null, Duration.ofMinutes(24), null, null, List.of());

        assertThrows(UnsupportedOperationException.class, () -> series.getSeasons().add(s1));
        assertThrows(UnsupportedOperationException.class, () -> series.getGenres().clear());
        assertThrows(UnsupportedOperationException.class, () -> ep1.getCredits().clear());
    }
}
