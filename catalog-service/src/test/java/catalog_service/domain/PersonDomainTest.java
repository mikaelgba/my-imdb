package catalog_service.domain;

import catalog_service.domain.exception.DomainException;
import catalog_service.domain.model.Person;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class PersonDomainTest {

    @Test
    @DisplayName("Person: deve criar e atualizar perfil com dados válidos")
    void shouldCreateAndUpdateValidPerson() {
        Person person = Person.create(
                UUID.randomUUID(),
                "  Hayao Miyazaki  ",
                "Diretor e cofundador do Studio Ghibli.",
                LocalDate.of(1941, 1, 5),
                "https://catalogo.com"
        );

        assertEquals("Hayao Miyazaki", person.getName());
        assertEquals(LocalDate.of(1941, 1, 5), person.getBirthDate());

        person.updateProfile(
                "Hayao Miyazaki",
                "Biografia atualizada.",
                LocalDate.of(1941, 1, 5),
                "https://catalogo.com"
        );

        assertEquals("Biografia atualizada.", person.getBio());
        assertEquals("https://catalogo.com", person.getPhotoUrl());
    }

    @Test
    @DisplayName("Person: deve rejeitar nome vazio ou data de nascimento futura")
    void shouldRejectInvalidPersonData() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        assertThrows(DomainException.class, () ->
                Person.create(UUID.randomUUID(), "  ", null, null, null)
        );
        assertThrows(DomainException.class, () ->
                Person.create(UUID.randomUUID(), "Ator Futuro", null, tomorrow, null)
        );

        Person valid = Person.create(UUID.randomUUID(), "Ator Válido", null, LocalDate.of(1990, 5, 10), null);
        assertThrows(DomainException.class, () ->
                valid.updateProfile("", null, null, null)
        );
        assertThrows(DomainException.class, () ->
                valid.updateProfile("Ator Válido", null, tomorrow, null)
        );
    }
}