package catalog_service.usecase;

import catalog_service.application.port.*;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.title.CreateTitleUseCase;
import catalog_service.application.usecase.title.DeleteTitleUseCase;
import catalog_service.application.usecase.title.GetTitleByIdUseCase;
import catalog_service.application.usecase.title.UpdateTitleUseCase;
import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.event.TitleCreatedEvent;
import catalog_service.domain.event.TitleDeletedEvent;
import catalog_service.domain.event.TitleDomainEvent;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class TitleUseCasesTest {

    @Mock private TitleRepositoryPort titleRepository;
    @Mock private GenreRepositoryPort genreRepository;
    @Mock private OutboxPort outboxPort;
    @Mock private TitleCachePort titleCache;
    @Mock private CreditResolver creditResolver;
    @Mock private IdGeneratorPort idGenerator;
    @Mock private AuthenticatedUserPort authenticatedUser;

    @InjectMocks private CreateTitleUseCase createTitleUseCase;
    @InjectMocks private UpdateTitleUseCase updateTitleUseCase;
    @InjectMocks private DeleteTitleUseCase deleteTitleUseCase;
    @InjectMocks private GetTitleByIdUseCase getTitleByIdUseCase;

    private final Genre docGenre = Genre.create(UUID.randomUUID(), "Documentário");

    @Test
    @DisplayName("CreateTitle: deve salvar título com createdBy/updatedBy do JWT e gravar TitleCreatedEvent no Outbox")
    void shouldCreateTitleAndSaveOutboxEvent() {
        UUID titleId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        when(idGenerator.generate()).thenReturn(titleId, eventId);
        when(genreRepository.findAllByIds(Set.of(docGenre.id()))).thenReturn(List.of(docGenre));
        when(creditResolver.resolve(any())).thenReturn(List.of());
        when(authenticatedUser.currentUserId()).thenReturn(Optional.of("creator-jwt-01"));
        when(titleRepository.save(any(Title.class))).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new CreateTitleUseCase.Command(
                "Cosmos", "Cosmos", "Série documental", MediaType.SERIES,
                MediaStatus.FINISHED, AgeRating.L, null, LocalDate.of(2014, 3, 9),
                null, null, Set.of(docGenre.id()), List.of()
        );

        Title created = createTitleUseCase.execute(cmd);

        assertEquals(titleId, created.getId());
        assertEquals("creator-jwt-01", created.getCreatedBy());
        assertEquals("creator-jwt-01", created.getUpdatedBy());
        verify(titleRepository).save(created);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TitleDomainEvent>> eventsCaptor = ArgumentCaptor.forClass(List.class);
        verify(outboxPort).saveEvents(eventsCaptor.capture());
        assertEquals(1, eventsCaptor.getValue().size());
        assertInstanceOf(TitleCreatedEvent.class, eventsCaptor.getValue().getFirst());
    }

    @Test
    @DisplayName("CreateTitle: deve falhar se algum gênero informado não existir")
    void shouldFailWhenGenreIsMissing() {
        UUID missingGenreId = UUID.randomUUID();
        when(genreRepository.findAllByIds(Set.of(missingGenreId))).thenReturn(List.of());

        var cmd = new CreateTitleUseCase.Command(
                "Filme", null, null, MediaType.MOVIE, MediaStatus.FINISHED,
                AgeRating.L, 120, null, null, null, Set.of(missingGenreId), List.of()
        );

        assertThrows(ResourceNotFoundException.class, () -> createTitleUseCase.execute(cmd));
        verify(titleRepository, never()).save(any());
        verify(outboxPort, never()).saveEvents(any());
    }

    @Test
    @DisplayName("UpdateTitle: deve atualizar título, atualizar updatedBy, gravar Outbox e invalidar cache Redis")
    void shouldUpdateTitlePublishOutboxAndEvictCache() {
        UUID titleId = UUID.randomUUID();
        Title existing = Title.create(
                titleId, "Old Title", null, null, MediaType.MOVIE, MediaStatus.FINISHED,
                AgeRating.AGE_12, Duration.ofMinutes(100), null, null, null,
                Set.of(docGenre), List.of(), "creator-jwt-01", UUID::randomUUID
        );
        existing.pullDomainEvents();

        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(existing));
        when(genreRepository.findAllByIds(Set.of(docGenre.id()))).thenReturn(List.of(docGenre));
        when(creditResolver.resolve(any())).thenReturn(List.of());
        when(authenticatedUser.currentUserId()).thenReturn(Optional.of("editor-jwt-02"));
        when(idGenerator.generate()).thenReturn(UUID.randomUUID());
        when(titleRepository.save(any(Title.class))).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new UpdateTitleUseCase.Command(
                titleId, "New Title", "Novo Título", "Sinopse", MediaStatus.FINISHED,
                AgeRating.AGE_14, 110, null, null, null, Set.of(docGenre.id()), List.of()
        );

        Title updated = updateTitleUseCase.execute(cmd);

        assertEquals("New Title", updated.getOriginalTitle());
        assertEquals("creator-jwt-01", updated.getCreatedBy());
        assertEquals("editor-jwt-02", updated.getUpdatedBy());
        verify(outboxPort).saveEvents(argThat(list -> list.size() == 1 && list.getFirst() instanceof TitleUpdatedEvent));
        verify(titleCache).evict(titleId);
    }

    @Test
    @DisplayName("DeleteTitle: deve aplicar soft delete com updatedBy, gravar Outbox e invalidar cache Redis")
    void shouldDeleteTitlePublishOutboxAndEvictCache() {
        UUID titleId = UUID.randomUUID();
        Title existing = Title.create(
                titleId, "Movie", null, null, MediaType.MOVIE, MediaStatus.FINISHED,
                AgeRating.L, Duration.ofMinutes(90), null, null, null,
                Set.of(docGenre), List.of(), "creator-jwt-01", UUID::randomUUID
        );
        existing.pullDomainEvents();

        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(existing));
        when(authenticatedUser.currentUserId()).thenReturn(Optional.of("admin-jwt-99"));
        when(idGenerator.generate()).thenReturn(UUID.randomUUID());

        deleteTitleUseCase.execute(titleId);

        assertTrue(existing.isDeleted());
        assertEquals("admin-jwt-99", existing.getUpdatedBy());
        verify(titleRepository).save(existing);
        verify(outboxPort).saveEvents(argThat(list -> list.size() == 1 && list.getFirst() instanceof TitleDeletedEvent));
        verify(titleCache).evict(titleId);
    }

    @Test
    @DisplayName("GetTitleById: deve retornar do cache Redis sem bater no banco quando houver cache hit")
    void shouldReturnFromCacheOnCacheHit() {
        UUID titleId = UUID.randomUUID();
        Title cached = Title.create(
                titleId, "Cached Anime", null, null, MediaType.ANIME, MediaStatus.ONGOING,
                AgeRating.AGE_14, null, null, null, null,
                Set.of(docGenre), List.of(), "creator-jwt-01", UUID::randomUUID
        );
        when(titleCache.get(titleId)).thenReturn(Optional.of(cached));

        Title result = getTitleByIdUseCase.execute(titleId);

        assertEquals(titleId, result.getId());
        verifyNoInteractions(titleRepository);
    }

    @Test
    @DisplayName("GetTitleById: deve buscar no banco e salvar no Redis quando houver cache miss")
    void shouldFetchFromDbAndPopulateCacheOnCacheMiss() {
        UUID titleId = UUID.randomUUID();
        Title fromDb = Title.create(
                titleId, "DB Anime", null, null, MediaType.ANIME, MediaStatus.ONGOING,
                AgeRating.AGE_14, null, null, null, null,
                Set.of(docGenre), List.of(), "creator-jwt-01", UUID::randomUUID
        );
        when(titleCache.get(titleId)).thenReturn(Optional.empty());
        when(titleRepository.findActiveById(titleId)).thenReturn(Optional.of(fromDb));

        Title result = getTitleByIdUseCase.execute(titleId);

        assertEquals(titleId, result.getId());
        verify(titleCache).put(fromDb);
    }
}
