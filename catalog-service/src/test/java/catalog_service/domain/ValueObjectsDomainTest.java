package catalog_service.domain;

import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ValueObjectsDomainTest {

    // --- DURATION ---
    @Test
    @DisplayName("Duration: deve formatar corretamente horas e minutos")
    void shouldFormatDurationProperly() {
        assertEquals("45m", Duration.ofMinutes(45).formatted());
        assertEquals("1h 05m", Duration.ofMinutes(65).formatted());
        assertEquals("2h 00m", Duration.ofMinutes(120).formatted());
    }

    @Test
    @DisplayName("Duration: deve rejeitar valores zero ou negativos")
    void shouldRejectNonPositiveDuration() {
        assertThrows(DomainException.class, () -> Duration.ofMinutes(0));
        assertThrows(DomainException.class, () -> Duration.ofMinutes(-10));
    }

    // --- GENRE ---
    @Test
    @DisplayName("Genre: deve normalizar acentos e espaços ao gerar o slug")
    void shouldGenerateNormalizedSlugForGenre() {
        Genre sciFi = Genre.create(UUID.randomUUID(), "Ficção Científica");
        Genre doc = Genre.create(UUID.randomUUID(), "  Documentário & História  ");

        assertEquals("ficcao-cientifica", sciFi.slug());
        assertEquals("documentario-historia", doc.slug());
    }

    @Test
    @DisplayName("Genre: deve rejeitar nome nulo ou em branco")
    void shouldRejectBlankGenreName() {
        assertThrows(DomainException.class, () -> Genre.create(UUID.randomUUID(), null));
        assertThrows(DomainException.class, () -> Genre.create(UUID.randomUUID(), "   "));
    }

    // --- CREDIT ---
    @Test
    @DisplayName("Credit: deve criar ator e dublador com nome de personagem válido")
    void shouldCreateActorAndVoiceActorWithCharacterName() {
        Credit actor = new Credit(UUID.randomUUID(), UUID.randomUUID(), "Bryan Cranston", CreditRole.ACTOR, "Walter White", 0);
        Credit voice = new Credit(UUID.randomUUID(), UUID.randomUUID(), "Yuki Kaji", CreditRole.VOICE_ACTOR, "Eren Yeager", 1);

        assertEquals("Walter White", actor.characterName());
        assertEquals("Eren Yeager", voice.characterName());
    }

    @Test
    @DisplayName("Credit: deve criar diretor, roteirista, produtor e criador sem personagem")
    void shouldCreateCrewRolesWithoutCharacterName() {
        assertDoesNotThrow(() -> new Credit(UUID.randomUUID(), UUID.randomUUID(), "Christopher Nolan", CreditRole.DIRECTOR, null, 0));
        assertDoesNotThrow(() -> new Credit(UUID.randomUUID(), UUID.randomUUID(), "Vince Gilligan", CreditRole.WRITER, "", 1));
        assertDoesNotThrow(() -> new Credit(UUID.randomUUID(), UUID.randomUUID(), "Kevin Feige", CreditRole.PRODUCER, null, 2));
        assertDoesNotThrow(() -> new Credit(UUID.randomUUID(), UUID.randomUUID(), "Hajime Isayama", CreditRole.CREATOR, null, 3));
    }

    @Test
    @DisplayName("Credit: deve rejeitar ator ou dublador sem nome de personagem")
    void shouldRejectActorOrVoiceActorWithoutCharacterName() {
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), UUID.randomUUID(), "Ator", CreditRole.ACTOR, null, 0)
        );
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), UUID.randomUUID(), "Dublador", CreditRole.VOICE_ACTOR, "   ", 0)
        );
    }

    @Test
    @DisplayName("Credit: deve rejeitar equipe técnica (diretor/roteirista) com nome de personagem preenchido")
    void shouldRejectCrewRoleWithCharacterName() {
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), UUID.randomUUID(), "Diretor", CreditRole.DIRECTOR, "Figurante", 0)
        );
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), UUID.randomUUID(), "Roteirista", CreditRole.WRITER, "Narrador", 0)
        );
    }

    @Test
    @DisplayName("Credit: deve rejeitar displayOrder negativo ou campos obrigatórios nulos")
    void shouldRejectInvalidCreditMetadata() {
        assertThrows(DomainException.class, () ->
                new Credit(null, UUID.randomUUID(), "Nome", CreditRole.DIRECTOR, null, 0)
        );
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), null, "Nome", CreditRole.DIRECTOR, null, 0)
        );
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), UUID.randomUUID(), "Nome", null, null, 0)
        );
        assertThrows(DomainException.class, () ->
                new Credit(UUID.randomUUID(), UUID.randomUUID(), "Nome", CreditRole.DIRECTOR, null, -1)
        );
    }
}
