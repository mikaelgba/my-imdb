package search.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import search.model.TitleDocument.CatalogTitleSnapshot;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TitleDocumentTest {

    @Test
    @DisplayName("Deve criar TitleDocument inicializando scores nulos, popularidade zero e participantes unificados")
    void shouldCreateDocumentWithInitialInvariantsAndUnifiedParticipants() {
        Instant occurredAt = Instant.parse("2026-12-04T15:35:00Z");

        CreditItem creator = new CreditItem("c1", "p1", "Vince Gilligan", "CREATOR", null, 0);
        CreditItem actor = new CreditItem("c2", "p2", "Bryan Cranston", "ACTOR", "Walter White", 1);
        CreditItem episodeDirector = new CreditItem("c3", "p3", "Adam Bernstein", "DIRECTOR", null, 0);

        EpisodeItem episode = new EpisodeItem("ep1", 1, "Pilot", "Sinopse ep 1", 58, LocalDate.of(2008, 1, 20), "https://catalogo.com", List.of(episodeDirector));
        SeasonItem season = new SeasonItem("s1", 1, "Temporada 1", LocalDate.of(2008, 1, 20), "https://catalogo.com", List.of(episode));

        CatalogTitleSnapshot snapshot = new CatalogTitleSnapshot(
                "01950000-0000-7000-8000-000000000204",
                "Breaking Bad",
                "Breaking Bad",
                "" + "Sinopse da série",
                TitleType.SERIES,
                "ONGOING",
                "AGE_18",
                58,
                LocalDate.of(2008, 1, 20),
                "https://catalogo.com",
                "https://catalogo.com",
                List.of(new GenreItem("g1", "Drama", "drama")),
                List.of(season),
                List.of(creator, actor),
                null,
                null,
                null,
                occurredAt,
                occurredAt
        );

        TitleDocument document = TitleDocument.createFrom(snapshot, occurredAt);

        assertThat(document.getId()).isEqualTo("01950000-0000-7000-8000-000000000204");
        assertThat(document.getSearchPopularityCount()).isZero();
        assertThat(document.getAverageRating()).isNull();
        assertThat(document.getTotalVotes()).isNull();
        assertThat(document.getAverageRatingRecent()).isNull();
        assertThat(document.getSearchableParticipants()).containsExactly("Vince Gilligan", "Bryan Cranston", "Adam Bernstein");
    }

    @Test
    @DisplayName("Deve preservar popularidade interna e ignorar eventos atrasados ao sincronizar com catálogo")
    void shouldPreservePopularityAndIgnoreOutdatedEvents() {
        Instant t1 = Instant.parse("2026-12-04T15:20:00Z");
        Instant t2 = Instant.parse("2026-12-04T15:25:00Z");

        TitleDocument document = TitleDocument.createFrom(buildMovieSnapshot("Oppenheimer", t1), t1);
        document.incrementSearchPopularity();
        document.incrementSearchPopularity();

        // Atualiza com evento mais recente (t2)
        document.syncWithCatalog(buildMovieSnapshot("Oppenheimer (Versão IMAX)", t2), t2);

        assertThat(document.getLocalizedTitle()).isEqualTo("Oppenheimer (Versão IMAX)");
        assertThat(document.getSearchPopularityCount()).isEqualTo(2L);
        assertThat(document.getLastCatalogEventAt()).isEqualTo(t2);

        // Tenta aplicar evento atrasado (t1 < t2) -> deve ser ignorado
        document.syncWithCatalog(buildMovieSnapshot("Título Antigo", t1), t1);

        assertThat(document.getLocalizedTitle()).isEqualTo("Oppenheimer (Versão IMAX)");
        assertThat(document.getLastCatalogEventAt()).isEqualTo(t2);
    }

    private CatalogTitleSnapshot buildMovieSnapshot(String localizedTitle, Instant timestamp) {
        return new CatalogTitleSnapshot(
                "01950000-0000-7000-8000-000000000201",
                "Oppenheimer",
                localizedTitle,
                "Sinopse",
                TitleType.MOVIE,
                "FINISHED",
                "AGE_16",
                180,
                LocalDate.of(2023, 7, 21),
                "https://catalogo.com",
                "https://catalogo.com",
                List.of(),
                List.of(),
                List.of(),
                null,
                null,
                null,
                timestamp,
                timestamp
        );
    }
}
