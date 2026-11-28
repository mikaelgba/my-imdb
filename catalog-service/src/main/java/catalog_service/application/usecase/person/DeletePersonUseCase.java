package catalog_service.application.usecase.person;

import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;

import java.util.UUID;

public class DeletePersonUseCase {

    private final PersonRepositoryPort personRepository;

    public DeletePersonUseCase(PersonRepositoryPort personRepository) {
        this.personRepository = personRepository;
    }

    public void execute(UUID id) {
        personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada."));

        if (personRepository.isReferencedInCredits(id)) {
            throw new DomainException("Não é possível excluir uma pessoa vinculada a elencos ou equipes técnicas.");
        }

        personRepository.deleteById(id);
    }
}
