package catalog_service.domain;

import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EpisodeDomainTest {

    @Test
    @DisplayName("Episode: deve criar episódio válido com elenco e equipe técnica próprios")
    void shouldCreateValidEpisodeWithCredits() {
        Credit director = new Credit(UUID.randomUUID(), UUID.randomUUID(), "Rian Johnson", CreditRole.DIRECTOR, null, 0);
        Credit guestActor = new Credit(UUID.randomUUID(), UUID.randomUUID(), "Bill Burr", CreditRole.ACTOR, "Mayfeld", 1);

        Episode ep = Episode.create(
                UUID.randomUUID(), 15, "Chapter 15: The Believer", "Sinopse",
                Duration.ofMinutes(38), LocalDate.of(2020, 12, 11), null, List.of(director, guestActor)
        );

        assertEquals(15, ep.getEpisodeNumber());
        assertEquals(38, ep.getDuration().minutes());
        assertEquals(2, ep.getCredits().size());
        assertFalse(ep.isDeleted());
    }

    @Test
    @DisplayName("Episode: deve rejeitar número <= 0, título vazio ou duração nula")
    void shouldRejectInvalidEpisodeCreation() {
        assertThrows(DomainException.class, () ->
                Episode.create(UUID.randomUUID(), 0, "Piloto", null, Duration.ofMinutes(40), null, null, List.of())
        );
        assertThrows(DomainException.class, () ->
                Episode.create(UUID.randomUUID(), 1, "  ", null, Duration.ofMinutes(40), null, null, List.of())
        );
        assertThrows(DomainException.class, () ->
                Episode.create(UUID.randomUUID(), 1, "Piloto", null, null, null, null, List.of())
        );
    }

    @Test
    @DisplayName("Episode: deve atualizar dados e substituir créditos corretamente")
    void shouldUpdateEpisodeDetailsAndCredits() {
        Episode ep = Episode.create(
                UUID.randomUUID(), 1, "Título Antigo", null, Duration.ofMinutes(24), null, null, List.of()
        );
        Credit writer = new Credit(UUID.randomUUID(), UUID.randomUUID(), "Roteirista Novo", CreditRole.WRITER, null, 0);

        ep.update(2, "Título Novo", "Nova sinopse", Duration.ofMinutes(26), LocalDate.now(), "http://img", List.of(writer));

        assertEquals(2, ep.getEpisodeNumber());
        assertEquals("Título Novo", ep.getTitle());
        assertEquals(26, ep.getDuration().minutes());
        assertEquals(1, ep.getCredits().size());
    }

    @Test
    @DisplayName("Episode: deve impedir edição ou nova exclusão após soft delete")
    void shouldBlockOperationsAfterSoftDelete() {
        Episode ep = Episode.create(
                UUID.randomUUID(), 1, "Piloto", null, Duration.ofMinutes(45), null, null, List.of()
        );

        ep.delete();
        assertTrue(ep.isDeleted());
        assertNotNull(ep.getDeletedAt());

        assertThrows(DomainException.class, () ->
                ep.update(1, "Editado", null, Duration.ofMinutes(50), null, null, List.of())
        );
        assertThrows(DomainException.class, ep::delete);
    }
}
