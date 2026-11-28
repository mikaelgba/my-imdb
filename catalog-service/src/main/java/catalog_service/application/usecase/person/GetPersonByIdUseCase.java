package catalog_service.application.usecase.person;

import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Person;

import java.util.UUID;

public class GetPersonByIdUseCase {

    private final PersonRepositoryPort personRepository;

    public GetPersonByIdUseCase(PersonRepositoryPort personRepository) {
        this.personRepository = personRepository;
    }

    public Person execute(UUID id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada."));
    }
}
