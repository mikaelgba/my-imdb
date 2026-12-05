package search.integration;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;
import search.repository.TitleRepository;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import static org.awaitility.Awaitility.await;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CatalogEventFlowIntegrationTest {

    private static final String TOPIC = "catalog.title.events";
    private static final String TITLE_ID = "01950000-0000-7000-8000-000000000201";

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    @Container
    static KafkaContainer kafkaContainer = new KafkaContainer(DockerImageName.parse("apache/kafka:3.9.0"));

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
        registry.add("spring.data.redis.host", () -> "localhost");
        registry.add("spring.data.redis.port", () -> "16379");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TitleRepository titleRepository;

    private WebTestClient webTestClient;
    private KafkaProducer<String, String> testProducer;

    @BeforeEach
    void setUp() {
        this.webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        titleRepository.deleteAll().block();

        Map<String, Object> producerProps = Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers(),
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class
        );
        testProducer = new KafkaProducer<>(producerProps);
    }

    @AfterEach
    void tearDown() {
        if (testProducer != null) {
            testProducer.close();
        }
    }

    @Test
    @DisplayName("Fluxo E2E: Deve criar, editar e excluir filme via eventos Kafka e refletir na API de busca")
    void shouldConsumeCreateUpdateAndDeleteEventsEndToEnd() throws Exception {
        // 1. Publica TITLE_CREATED no Kafka
        String createdJson = """
                {
                  "eventId": "01950000-0000-7000-8000-000000009001",
                  "occurredAt": "2026-12-04T15:20:00Z",
                  "title": {
                    "id": "01950000-0000-7000-8000-000000000201",
                    "originalTitle": "Oppenheimer",
                    "localizedTitle": "Oppenheimer",
                    "synopsis": "A história do físico teórico americano J. Robert Oppenheimer.",
                    "type": "MOVIE",
                    "status": "FINISHED",
                    "ageRating": "AGE_16",
                    "durationInMinutes": 180,
                    "releaseDate": "2023-07-21",
                    "posterUrl": "https://catalogo.com",
                    "bannerUrl": "https://catalogo.com",
                    "genres": [{"id": "g1", "name": "Drama", "slug": "drama"}],
                    "seasons": [],
                    "credits": [{"id": "c1", "personId": "p1", "personName": "Christopher Nolan", "role": "DIRECTOR", "displayOrder": 0}]
                  }
                }
                """;
        publishEvent("TITLE_CREATED", TITLE_ID, createdJson);

        // Aguarda processamento assíncrono e valida via GET /api/v1/search/{id}
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                webTestClient.get()
                        .uri("/api/v1/search/{id}", TITLE_ID)
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody()
                        .jsonPath("$.id").isEqualTo(TITLE_ID)
                        .jsonPath("$.localizedTitle").isEqualTo("Oppenheimer")
                        .jsonPath("$.averageRating").doesNotExist()
        );

        // Valida busca textual ponderada (por diretor Christopher Nolan)
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/search")
                        .queryParam("query", "Christopher Nolan")
                        .queryParam("type", "MOVIE")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].localizedTitle").isEqualTo("Oppenheimer");

        // 2. Publica TITLE_UPDATED no Kafka
        String updatedJson = """
                {
                  "eventId": "01950000-0000-7000-8000-000000009002",
                  "occurredAt": "2026-12-04T15:25:00Z",
                  "title": {
                    "id": "01950000-0000-7000-8000-000000000201",
                    "originalTitle": "Oppenheimer",
                    "localizedTitle": "Oppenheimer (Versão IMAX)",
                    "synopsis": "Sinopse revisada.",
                    "type": "MOVIE",
                    "status": "FINISHED",
                    "ageRating": "AGE_16",
                    "durationInMinutes": 181,
                    "releaseDate": "2023-07-21",
                    "genres": [{"id": "g1", "name": "Drama", "slug": "drama"}],
                    "seasons": [],
                    "credits": []
                  }
                }
                """;
        publishEvent("TITLE_UPDATED", TITLE_ID, updatedJson);

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                webTestClient.get()
                        .uri("/api/v1/search/{id}", TITLE_ID)
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody()
                        .jsonPath("$.localizedTitle").isEqualTo("Oppenheimer (Versão IMAX)")
                        .jsonPath("$.durationInMinutes").isEqualTo(181)
        );

        // 3. Publica TITLE_DELETED no Kafka
        String deletedJson = """
                {
                  "eventId": "01950000-0000-7000-8000-000000009003",
                  "titleId": "01950000-0000-7000-8000-000000000201",
                  "occurredAt": "2026-12-04T15:30:00Z"
                }
                """;
        publishEvent("TITLE_DELETED", TITLE_ID, deletedJson);

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                webTestClient.get()
                        .uri("/api/v1/search/{id}", TITLE_ID)
                        .exchange()
                        .expectStatus().isNotFound()
        );
    }

    private void publishEvent(String eventType, String key, String payload) throws Exception {
        ProducerRecord<String, String> record = new ProducerRecord<>(TOPIC, key, payload);
        record.headers().add("eventType", eventType.getBytes(StandardCharsets.UTF_8));
        testProducer.send(record).get();
    }
}