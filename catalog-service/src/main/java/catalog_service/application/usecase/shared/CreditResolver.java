package catalog_service.application.usecase.shared;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Person;
import catalog_service.domain.vo.Credit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CreditResolver {

    public record CreditInput(UUID personId, CreditRole role, String characterName, int displayOrder) {
    }

    private final PersonRepositoryPort personRepository;
    private final IdGeneratorPort idGenerator;

    public CreditResolver(PersonRepositoryPort personRepository, IdGeneratorPort idGenerator) {
        this.personRepository = personRepository;
        this.idGenerator = idGenerator;
    }

    public List<Credit> resolve(List<CreditInput> inputs) {
        if (inputs == null || inputs.isEmpty()) {
            return List.of();
        }

        Set<UUID> personIds = inputs.stream()
                .map(CreditInput::personId)
                .collect(Collectors.toSet());

        Map<UUID, Person> peopleById = personRepository.findAllByIds(personIds).stream()
                .collect(Collectors.toMap(Person::getId, Function.identity()));

        if (peopleById.size() != personIds.size()) {
            throw new ResourceNotFoundException("Uma ou mais pessoas informadas nos créditos não foram encontradas.");
        }

        return inputs.stream()
                .map(input -> new Credit(
                        idGenerator.generate(),
                        input.personId(),
                        peopleById.get(input.personId()).getName(),
                        input.role(),
                        input.characterName(),
                        input.displayOrder()
                ))
                .toList();
    }
}
