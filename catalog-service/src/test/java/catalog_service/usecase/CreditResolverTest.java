package catalog_service.usecase;

import catalog_service.application.port.IdGeneratorPort;
import catalog_service.application.port.PersonRepositoryPort;
import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.shared.CreditResolver.CreditInput;
import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Person;
import catalog_service.domain.vo.Credit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditResolverTest {

    @Mock private PersonRepositoryPort personRepository;
    @Mock private IdGeneratorPort idGenerator;

    @InjectMocks private CreditResolver creditResolver;

    @Test
    @DisplayName("CreditResolver: deve resolver lista de créditos em lote associando nomes corretos")
    void shouldResolveCreditsInBatch() {
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        Person p1 = Person.create(p1Id, "Makoto Shinkai", null, null, null);
        Person p2 = Person.create(p2Id, "Ryunosuke Kamiki", null, null, null);

        when(personRepository.findAllByIds(Set.of(p1Id, p2Id))).thenReturn(List.of(p1, p2));
        when(idGenerator.generate()).thenReturn(UUID.randomUUID(), UUID.randomUUID());

        List<CreditInput> inputs = List.of(
                new CreditInput(p1Id, CreditRole.DIRECTOR, null, 0),
                new CreditInput(p2Id, CreditRole.VOICE_ACTOR, "Taki Tachibana", 1)
        );

        List<Credit> credits = creditResolver.resolve(inputs);

        assertEquals(2, credits.size());
        assertEquals("Makoto Shinkai", credits.get(0).personName());
        assertEquals("Taki Tachibana", credits.get(1).characterName());
    }

    @Test
    @DisplayName("CreditResolver: deve lançar ResourceNotFoundException se alguma pessoa não existir")
    void shouldThrowNotFoundWhenAnyPersonIsMissing() {
        UUID p1Id = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        Person p1 = Person.create(p1Id, "Pessoa Existente", null, null, null);

        when(personRepository.findAllByIds(Set.of(p1Id, missingId))).thenReturn(List.of(p1));

        List<CreditResolver.CreditInput> inputs = List.of(
                new CreditInput(p1Id, CreditRole.DIRECTOR, null, 0),
                new CreditInput(missingId, CreditRole.ACTOR, "Personagem", 1)
        );

        assertThrows(ResourceNotFoundException.class, () -> creditResolver.resolve(inputs));
    }

    @Test
    @DisplayName("CreditResolver: deve retornar lista vazia quando entrada for nula ou vazia sem consultar banco")
    void shouldReturnEmptyListWhenInputsAreNullOrEmpty() {
        assertTrue(creditResolver.resolve(null).isEmpty());
        assertTrue(creditResolver.resolve(List.of()).isEmpty());
        verifyNoInteractions(personRepository);
    }
}
