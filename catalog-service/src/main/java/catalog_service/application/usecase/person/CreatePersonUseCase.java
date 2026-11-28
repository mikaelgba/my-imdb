package catalog_service.application.usecase.person;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.model.Person;

import java.time.LocalDate;

public class CreatePersonUseCase {

    public record Command(String name, String bio, LocalDate birthDate, String photoUrl) {}

    private final PersonRepositoryPort personRepository;
    private final IdGeneratorPort idGenerator;

    public CreatePersonUseCase(PersonRepositoryPort personRepository, IdGeneratorPort idGenerator) {
        this.personRepository = personRepository;
        this.idGenerator = idGenerator;
    }

    public Person execute(Command cmd) {
        Person person = Person.create(
                idGenerator.generate(),
                cmd.name(),
                cmd.bio(),
                cmd.birthDate(),
                cmd.photoUrl()
        );
        return personRepository.save(person);
    }
}
