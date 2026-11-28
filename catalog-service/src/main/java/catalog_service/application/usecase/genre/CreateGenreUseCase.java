package catalog_service.application.usecase.genre;

import catalog_service.application.port.GenreRepositoryPort;
import catalog_service.application.port.IdGeneratorPort;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.vo.Genre;

public class CreateGenreUseCase {

    private final GenreRepositoryPort genreRepository;
    private final IdGeneratorPort idGenerator;

    public CreateGenreUseCase(GenreRepositoryPort genreRepository, IdGeneratorPort idGenerator) {
        this.genreRepository = genreRepository;
        this.idGenerator = idGenerator;
    }

    public Genre execute(String name) {
        Genre genre = Genre.create(idGenerator.generate(), name);
        if (genreRepository.existsBySlug(genre.slug())) {
            throw new DomainException("Já existe um gênero cadastrado com o identificador: " + genre.slug());
        }
        return genreRepository.save(genre);
    }
}
