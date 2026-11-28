package catalog_service.infrastructure.adapter.out.persistence.adapter;

import catalog_service.application.port.GenreRepositoryPort;
import catalog_service.domain.vo.Genre;
import catalog_service.infrastructure.adapter.out.persistence.mapper.GenrePersistenceMapper;
import catalog_service.infrastructure.adapter.out.persistence.repository.SpringGenreRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class GenrePersistenceAdapter implements GenreRepositoryPort {

    private final SpringGenreRepository repository;
    private final GenrePersistenceMapper mapper;

    public GenrePersistenceAdapter(SpringGenreRepository repository, GenrePersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Genre save(Genre genre) {
        var saved = repository.save(mapper.toEntity(genre));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Genre> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return repository.existsBySlug(slug);
    }

    @Override
    public List<Genre> findAllByIds(Set<UUID> ids) {
        return repository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Genre> findAll() {
        return repository.findAll(Sort.by("name")).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean isUsedInTitles(UUID genreId) {
        return repository.isUsedInTitles(genreId);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
