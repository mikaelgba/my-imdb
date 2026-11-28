package catalog_service.application.usecase.genre;

import catalog_service.application.port.GenreRepositoryPort;
import catalog_service.domain.vo.Genre;
import java.util.List;

public class ListGenresUseCase {

    private final GenreRepositoryPort genreRepository;

    public ListGenresUseCase(GenreRepositoryPort genreRepository) {
        this.genreRepository = genreRepository;
    }

    public List<Genre> execute() {
        return genreRepository.findAll();
    }
}
