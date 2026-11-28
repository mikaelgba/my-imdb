package catalog_service.application.usecase.person;

import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.model.Person;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;

public class ListPeopleUseCase {

    private final PersonRepositoryPort personRepository;

    public ListPeopleUseCase(PersonRepositoryPort personRepository) {
        this.personRepository = personRepository;
    }

    public PageResult<Person> execute(String nameFilter, PageQuery query) {
        return personRepository.findAll(nameFilter, query);
    }
}
