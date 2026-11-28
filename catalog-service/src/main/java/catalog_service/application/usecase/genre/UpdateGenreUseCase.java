package catalog_service.application.usecase.genre;

import catalog_service.application.port.GenreRepositoryPort;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.vo.Genre;
import java.util.UUID;

public class UpdateGenreUseCase {

    private final GenreRepositoryPort genreRepository;

    public UpdateGenreUseCase(GenreRepositoryPort genreRepository) {
        this.genreRepository = genreRepository;
    }

    public Genre execute(UUID id, String newName) {
        Genre existing = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gênero não encontrado."));

        Genre updated = Genre.create(existing.id(), newName);

        if (!existing.slug().equals(updated.slug()) && genreRepository.existsBySlug(updated.slug())) {
            throw new DomainException("Já existe outro gênero com o identificador: " + updated.slug());
        }

        return genreRepository.save(updated);
    }
}
