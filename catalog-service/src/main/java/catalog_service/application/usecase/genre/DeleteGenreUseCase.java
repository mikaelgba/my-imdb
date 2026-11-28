package catalog_service.application.usecase.genre;

import catalog_service.application.port.GenreRepositoryPort;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;

import java.util.UUID;

public class DeleteGenreUseCase {

    private final GenreRepositoryPort genreRepository;

    public DeleteGenreUseCase(GenreRepositoryPort genreRepository) {
        this.genreRepository = genreRepository;
    }

    public void execute(UUID id) {
        genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gênero não encontrado."));

        if (genreRepository.isUsedInTitles(id)) {
            throw new DomainException("Não é possível excluir um gênero associado a títulos existentes.");
        }

        genreRepository.deleteById(id);
    }
}
