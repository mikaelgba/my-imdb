package catalog_service.application.usecase.person;

import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Person;

import java.time.LocalDate;
import java.util.UUID;

public class UpdatePersonUseCase {

    public record Command(UUID id, String name, String bio,
                          LocalDate birthDate, String photoUrl) {
    }

    private final PersonRepositoryPort personRepository;

    public UpdatePersonUseCase(PersonRepositoryPort personRepository) {
        this.personRepository = personRepository;
    }

    public Person execute(Command cmd) {
        Person person = personRepository.findById(cmd.id())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada."));

        person.updateProfile(cmd.name(), cmd.bio(), cmd.birthDate(), cmd.photoUrl());
        return personRepository.save(person);
    }
}