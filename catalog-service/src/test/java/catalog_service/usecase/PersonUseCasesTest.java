package catalog_service.usecase;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.application.usecase.person.CreatePersonUseCase;
import catalog_service.application.usecase.person.DeletePersonUseCase;
import catalog_service.application.usecase.person.GetPersonByIdUseCase;
import catalog_service.application.usecase.person.UpdatePersonUseCase;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Person;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonUseCasesTest {

    @Mock private PersonRepositoryPort personRepository;
    @Mock private IdGeneratorPort idGenerator;

    @InjectMocks private CreatePersonUseCase createPersonUseCase;
    @InjectMocks private UpdatePersonUseCase updatePersonUseCase;
    @InjectMocks private DeletePersonUseCase deletePersonUseCase;

    @Test
    @DisplayName("CreatePerson: deve salvar pessoa com ID gerado")
    void shouldCreatePerson() {
        UUID id = UUID.randomUUID();
        when(idGenerator.generate()).thenReturn(id);
        when(personRepository.save(any(Person.class))).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new CreatePersonUseCase.Command("Christopher Nolan", "Diretor", LocalDate.of(1970, 7, 30), null);
        Person created = createPersonUseCase.execute(cmd);

        assertEquals(id, created.getId());
        assertEquals("Christopher Nolan", created.getName());
        verify(personRepository).save(created);
    }

    @Test
    @DisplayName("UpdatePerson: deve lançar ResourceNotFoundException quando ID não existe")
    void shouldThrowNotFoundWhenUpdatingMissingPerson() {
        UUID id = UUID.randomUUID();
        when(personRepository.findById(id)).thenReturn(Optional.empty());

        var cmd = new UpdatePersonUseCase.Command(id, "Nome", null, null, null);
        assertThrows(ResourceNotFoundException.class, () -> updatePersonUseCase.execute(cmd));
    }

    @Test
    @DisplayName("DeletePerson: deve bloquear exclusão se pessoa estiver referenciada em créditos")
    void shouldBlockDeleteWhenPersonIsReferencedInCredits() {
        UUID id = UUID.randomUUID();
        Person existing = Person.create(id, "Cillian Murphy", null, null, null);

        when(personRepository.findById(id)).thenReturn(Optional.of(existing));
        when(personRepository.isReferencedInCredits(id)).thenReturn(true);

        assertThrows(DomainException.class, () -> deletePersonUseCase.execute(id));
        verify(personRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("DeletePerson: deve excluir pessoa sem créditos vinculados")
    void shouldDeleteUnreferencedPerson() {
        UUID id = UUID.randomUUID();
        Person existing = Person.create(id, "Ator Sem Filmes", null, null, null);

        when(personRepository.findById(id)).thenReturn(Optional.of(existing));
        when(personRepository.isReferencedInCredits(id)).thenReturn(false);

        deletePersonUseCase.execute(id);

        verify(personRepository).deleteById(id);
    }

    @Test
    @DisplayName("GetPersonById: deve retornar pessoa existente ou lançar ResourceNotFoundException")
    void shouldGetPersonByIdOrThrowNotFound() {
        UUID id = UUID.randomUUID();
        Person person = Person.create(id, "Guillermo del Toro", null, null, null);
        when(personRepository.findById(id)).thenReturn(Optional.of(person));

        GetPersonByIdUseCase getUseCase = new GetPersonByIdUseCase(personRepository);
        assertEquals("Guillermo del Toro", getUseCase.execute(id).getName());

        UUID missing = UUID.randomUUID();
        when(personRepository.findById(missing)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> getUseCase.execute(missing));
    }
}
