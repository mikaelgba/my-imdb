package search.model;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import search.dto.event.CatalogTitleEvent;
import search.dto.event.TitleCreatedEvent;
import search.dto.event.TitleDeletedEvent;
import search.dto.event.TitleUpdatedEvent;
import search.messaging.CatalogEventParser;
import tools.jackson.databind.json.JsonMapper;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CatalogEventParserTest {

    private CatalogEventParser parser;

    @BeforeEach
    void setUp() {
        parser = new CatalogEventParser(JsonMapper.builder().build());
    }

    @Test
    @DisplayName("Deve desserializar evento TITLE_CREATED com sucesso")
    void shouldParseTitleCreatedEvent() {
        String json = """
                {
                  "eventId": "01950000-0000-7000-8000-000000009001",
                  "occurredAt": "2026-12-04T15:20:00Z",
                  "title": {
                    "id": "01950000-0000-7000-8000-000000000201",
                    "originalTitle": "Oppenheimer",
                    "localizedTitle": "Oppenheimer",
                    "synopsis": "A história do físico teórico americano.",
                    "type": "MOVIE",
                    "status": "FINISHED",
                    "ageRating": "AGE_16",
                    "durationInMinutes": 180,
                    "releaseDate": "2023-07-21",
                    "genres": [{"id": "g1", "name": "Drama", "slug": "drama"}],
                    "seasons": [],
                    "credits": [{"id": "c1", "personId": "p1", "personName": "Christopher Nolan", "role": "DIRECTOR", "displayOrder": 0}]
                  }
                }
                """;

        ConsumerRecord<String, String> record = buildRecord("TITLE_CREATED", json);
        CatalogTitleEvent event = parser.parse(record);

        assertThat(event).isInstanceOf(TitleCreatedEvent.class);
        TitleCreatedEvent created = (TitleCreatedEvent) event;
        assertThat(created.title().localizedTitle()).isEqualTo("Oppenheimer");
        assertThat(created.title().averageRating()).isNull();
    }

    @Test
    @DisplayName("Deve filtrar temporadas e episódios com deletedAt preenchido ao converter snapshot")
    void shouldFilterSoftDeletedSeasonsAndEpisodes() {
        String json = """
                {
                  "eventId": "01950000-0000-7000-8000-000000009005",
                  "occurredAt": "2026-12-04T15:42:00Z",
                  "title": {
                    "id": "01950000-0000-7000-8000-000000000204",
                    "originalTitle": "Breaking Bad",
                    "localizedTitle": "Breaking Bad",
                    "type": "SERIES",
                    "status": "FINISHED",
                    "seasons": [
                      {
                        "id": "s1",
                        "seasonNumber": 1,
                        "title": "Temporada 1",
                        "deletedAt": null,
                        "episodes": [
                          {"id": "ep1", "episodeNumber": 1, "title": "Pilot", "deletedAt": null},
                          {"id": "ep2", "episodeNumber": 2, "title": "Removido", "deletedAt": "2026-12-04T16:00:00Z"}
                        ]
                      },
                      {
                        "id": "s2",
                        "seasonNumber": 2,
                        "title": "Temporada Excluída",
                        "deletedAt": "2026-12-04T16:00:00Z",
                        "episodes": []
                      }
                    ]
                  }
                }
                """;

        TitleUpdatedEvent updated = (TitleUpdatedEvent) parser.parse(buildRecord("TITLE_UPDATED", json));
        TitleDocument.CatalogTitleSnapshot snapshot = updated.title().toSnapshot();

        assertThat(snapshot.activeSeasons()).hasSize(1);
        assertThat(snapshot.activeSeasons().getFirst().episodes()).hasSize(1);
        assertThat(snapshot.activeSeasons().getFirst().episodes().getFirst().title()).isEqualTo("Pilot");
    }

    @Test
    @DisplayName("Deve desserializar evento TITLE_DELETED com sucesso")
    void shouldParseTitleDeletedEvent() {
        String json = """
                {
                  "eventId": "01950000-0000-7000-8000-000000009003",
                  "titleId": "01950000-0000-7000-8000-000000000201",
                  "occurredAt": "2026-12-04T15:30:00Z"
                }
                """;

        CatalogTitleEvent event = parser.parse(buildRecord("TITLE_DELETED", json));

        assertThat(event).isInstanceOf(TitleDeletedEvent.class);
        assertThat(((TitleDeletedEvent) event).titleId()).isEqualTo("01950000-0000-7000-8000-000000000201");
    }

    @Test
    @DisplayName("Deve lançar exceção quando header eventType estiver ausente ou desconhecido")
    void shouldThrowExceptionWhenHeaderIsInvalid() {
        ConsumerRecord<String, String> recordWithoutHeader = new ConsumerRecord<>("catalog.title.events", 0, 0L, "k1", "{}");

        assertThatThrownBy(() -> parser.parse(recordWithoutHeader))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("eventType");
    }

    private ConsumerRecord<String, String> buildRecord(String eventType, String payload) {
        ConsumerRecord<String, String> record = new ConsumerRecord<>("catalog.title.events", 0, 0L, "key-1", payload);
        record.headers().add("eventType", eventType.getBytes(StandardCharsets.UTF_8));
        return record;
    }
}
