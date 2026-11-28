package catalog_service.usecase;

import catalog_service.application.port.GenreRepositoryPort;
import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.usecase.genre.CreateGenreUseCase;
import catalog_service.application.usecase.genre.DeleteGenreUseCase;
import catalog_service.application.usecase.genre.UpdateGenreUseCase;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenreUseCasesTest {

    @Mock private GenreRepositoryPort genreRepository;
    @Mock private IdGeneratorPort idGenerator;

    @InjectMocks private CreateGenreUseCase createGenreUseCase;
    @InjectMocks private UpdateGenreUseCase updateGenreUseCase;
    @InjectMocks private DeleteGenreUseCase deleteGenreUseCase;

    @Test
    @DisplayName("CreateGenre: deve criar gênero quando slug não existe")
    void shouldCreateGenreSuccessfully() {
        UUID id = UUID.randomUUID();
        when(idGenerator.generate()).thenReturn(id);
        when(genreRepository.existsBySlug("documentario")).thenReturn(false);
        when(genreRepository.save(any(Genre.class))).thenAnswer(inv -> inv.getArgument(0));

        Genre result = createGenreUseCase.execute("Documentário");

        assertEquals(id, result.id());
        assertEquals("documentario", result.slug());
        verify(genreRepository).save(result);
    }

    @Test
    @DisplayName("CreateGenre: deve lançar DomainException se slug já existir")
    void shouldRejectDuplicateGenreSlug() {
        when(idGenerator.generate()).thenReturn(UUID.randomUUID());
        when(genreRepository.existsBySlug("documentario")).thenReturn(true);

        assertThrows(DomainException.class, () -> createGenreUseCase.execute("Documentário"));
        verify(genreRepository, never()).save(any());
    }

    @Test
    @DisplayName("UpdateGenre: deve atualizar gênero existente ou falhar se não encontrado")
    void shouldUpdateGenreOrThrowNotFound() {
        UUID id = UUID.randomUUID();
        Genre existing = new Genre(id, "Documetário", "documetario");

        when(genreRepository.findById(id)).thenReturn(Optional.of(existing));
        when(genreRepository.existsBySlug("documentario")).thenReturn(false);
        when(genreRepository.save(any(Genre.class))).thenAnswer(inv -> inv.getArgument(0));

        Genre updated = updateGenreUseCase.execute(id, "Documentário");
        assertEquals("Documentário", updated.name());
        assertEquals("documentario", updated.slug());

        UUID missingId = UUID.randomUUID();
        when(genreRepository.findById(missingId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> updateGenreUseCase.execute(missingId, "Ação"));
    }

    @Test
    @DisplayName("DeleteGenre: deve impedir exclusão de gênero vinculado a títulos")
    void shouldPreventDeletingGenreInUse() {
        UUID id = UUID.randomUUID();
        when(genreRepository.findById(id)).thenReturn(Optional.of(new Genre(id, "Ação", "acao")));
        when(genreRepository.isUsedInTitles(id)).thenReturn(true);

        assertThrows(DomainException.class, () -> deleteGenreUseCase.execute(id));
        verify(genreRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("DeleteGenre: deve excluir gênero livre com sucesso")
    void shouldDeleteUnusedGenre() {
        UUID id = UUID.randomUUID();
        when(genreRepository.findById(id)).thenReturn(Optional.of(new Genre(id, "Ação", "acao")));
        when(genreRepository.isUsedInTitles(id)).thenReturn(false);

        deleteGenreUseCase.execute(id);

        verify(genreRepository).deleteById(id);
    }
}
