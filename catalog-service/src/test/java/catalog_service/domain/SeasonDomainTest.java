package catalog_service.domain;

import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.vo.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SeasonDomainTest {

    @Test
    @DisplayName("Season: deve adicionar episódios e calcular duração total ignorando deletados")
    void shouldAddEpisodesAndCalculateTotalDuration() {
        Season season = Season.create(UUID.randomUUID(), 1, "Arco Inicial", LocalDate.now(), null);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "Ep 1", null, Duration.ofMinutes(24), null, null, List.of());
        Episode ep2 = Episode.create(UUID.randomUUID(), 2, "Ep 2", null, Duration.ofMinutes(26), null, null, List.of());

        season.addEpisode(ep1);
        season.addEpisode(ep2);
        assertEquals(50, season.totalDurationInMinutes());

        // Ao remover ep1, duração total deve cair para 26
        season.removeEpisode(ep1.getId());
        assertEquals(26, season.totalDurationInMinutes());
    }

    @Test
    @DisplayName("Season: deve rejeitar episódio ativo com número duplicado, mas permitir se o anterior foi deletado")
    void shouldPreventDuplicateActiveEpisodeNumberButAllowAfterDelete() {
        Season season = Season.create(UUID.randomUUID(), 1, "Temporada 1", null, null);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "Ep 1 Original", null, Duration.ofMinutes(24), null, null, List.of());
        Episode ep1Duplicado = Episode.create(UUID.randomUUID(), 1, "Ep 1 Duplicado", null, Duration.ofMinutes(24), null, null, List.of());

        season.addEpisode(ep1);
        assertThrows(DomainException.class, () -> season.addEpisode(ep1Duplicado));

        // Após excluir logicamente o primeiro ep1, o número 1 fica livre novamente
        season.removeEpisode(ep1.getId());
        assertDoesNotThrow(() -> season.addEpisode(ep1Duplicado));
    }

    @Test
    @DisplayName("Season: deve lançar ResourceNotFoundException ao buscar episódio inexistente ou deletado")
    void shouldThrowNotFoundForMissingOrDeletedEpisode() {
        Season season = Season.create(UUID.randomUUID(), 1, "Temporada 1", null, null);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "Ep 1", null, Duration.ofMinutes(24), null, null, List.of());
        season.addEpisode(ep1);

        assertThrows(ResourceNotFoundException.class, () -> season.findActiveEpisode(UUID.randomUUID()));

        season.removeEpisode(ep1.getId());
        assertThrows(ResourceNotFoundException.class, () -> season.findActiveEpisode(ep1.getId()));
    }

    @Test
    @DisplayName("Season: excluir temporada deve marcar todos os episódios ativos como excluídos em cascata")
    void shouldCascadeDeleteToAllActiveEpisodes() {
        Season season = Season.create(UUID.randomUUID(), 1, "Temporada 1", null, null);
        Episode ep1 = Episode.create(UUID.randomUUID(), 1, "Ep 1", null, Duration.ofMinutes(24), null, null, List.of());
        Episode ep2 = Episode.create(UUID.randomUUID(), 2, "Ep 2", null, Duration.ofMinutes(24), null, null, List.of());
        season.addEpisode(ep1);
        season.addEpisode(ep2);

        season.delete();

        assertTrue(season.isDeleted());
        assertTrue(ep1.isDeleted());
        assertTrue(ep2.isDeleted());
        assertThrows(DomainException.class, () ->
                season.addEpisode(Episode.create(UUID.randomUUID(), 3, "Ep 3", null, Duration.ofMinutes(24), null, null, List.of()))
        );
    }
}
