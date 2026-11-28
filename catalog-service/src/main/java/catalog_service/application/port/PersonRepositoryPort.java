package catalog_service.application.port;

import catalog_service.domain.model.Person;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface PersonRepositoryPort {

    Person save(Person person);

    Optional<Person> findById(UUID id);

    List<Person> findAllByIds(Set<UUID> ids);

    PageResult<Person> findAll(String nameFilter, PageQuery query);

    boolean isReferencedInCredits(UUID personId);

    void deleteById(UUID id);
}
