package catalog_service.infrastructure.adapter.out.persistence.adapter;

import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.model.Person;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;
import catalog_service.infrastructure.adapter.out.persistence.entity.PersonJpaEntity;
import catalog_service.infrastructure.adapter.out.persistence.mapper.PersonPersistenceMapper;
import catalog_service.infrastructure.adapter.out.persistence.repository.SpringPersonRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class PersonPersistenceAdapter implements PersonRepositoryPort {

    private final SpringPersonRepository repository;
    private final PersonPersistenceMapper mapper;

    public PersonPersistenceAdapter(SpringPersonRepository repository, PersonPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Person save(Person person) {
        var saved = repository.save(mapper.toEntity(person));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Person> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Person> findAllByIds(Set<UUID> ids) {
        return repository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public PageResult<Person> findAll(String nameFilter, PageQuery query) {
        PageRequest pageable = PageRequest.of(query.page(), query.size(), Sort.by("name").ascending());
        Page<PersonJpaEntity> page = (nameFilter != null && !nameFilter.isBlank())
                ? repository.findByNameContainingIgnoreCase(nameFilter.trim(), pageable)
                : repository.findAll(pageable);

        return new PageResult<>(
                page.getContent().stream().map(mapper::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public boolean isReferencedInCredits(UUID personId) {
        return repository.isReferencedInCredits(personId);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
