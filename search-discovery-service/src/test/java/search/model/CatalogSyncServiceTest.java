package search.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import search.dto.event.TitleCreatedEvent;
import search.dto.event.TitleDeletedEvent;
import search.dto.event.TitlePayload;
import search.dto.event.TitleUpdatedEvent;
import search.repository.TitleRepository;
import search.service.CatalogSyncService;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogSyncServiceTest {

    @Mock
    private TitleRepository titleRepository;

    @Mock
    private ReactiveStringRedisTemplate redisTemplate;

    @InjectMocks
    private CatalogSyncService catalogSyncService;

    @Test
    @DisplayName("Deve criar novo documento no MongoDB e invalidar cache quando receber TITLE_CREATED")
    void shouldCreateNewDocumentAndEvictCache() {
        String titleId = "01950000-0000-7000-8000-000000000201";
        Instant now = Instant.parse("2026-12-04T15:20:00Z");
        TitleCreatedEvent event = new TitleCreatedEvent("evt-1", now, buildPayload(titleId, "Oppenheimer", now));

        when(titleRepository.findById(titleId)).thenReturn(Mono.empty());
        when(titleRepository.save(any(TitleDocument.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
        when(redisTemplate.delete(any(String[].class))).thenReturn(Mono.just(2L));

        StepVerifier.create(catalogSyncService.processEvent(event))
                .verifyComplete();

        verify(titleRepository).save(any(TitleDocument.class));
        verify(redisTemplate).delete(any(String[].class));
    }

    @Test
    @DisplayName("Deve prosseguir sem erro mesmo se o Redis falhar durante a invalidação de cache")
    void shouldCompleteEvenWhenRedisEvictionFails() {
        String titleId = "01950000-0000-7000-8000-000000000201";
        Instant now = Instant.parse("2026-12-04T15:25:00Z");
        TitleUpdatedEvent event = new TitleUpdatedEvent("evt-2", now, buildPayload(titleId, "Oppenheimer IMAX", now));

        TitleDocument existing = TitleDocument.createFrom(buildPayload(titleId, "Oppenheimer", now.minusSeconds(60)).toSnapshot(), now.minusSeconds(60));

        when(titleRepository.findById(titleId)).thenReturn(Mono.just(existing));
        when(titleRepository.save(any(TitleDocument.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
        when(redisTemplate.delete(any(String[].class))).thenReturn(Mono.error(new RuntimeException("Redis connection refused")));

        StepVerifier.create(catalogSyncService.processEvent(event))
                .verifyComplete();

        verify(titleRepository).save(existing);
    }

    @Test
    @DisplayName("Deve ignorar evento TITLE_UPDATED atrasado sem salvar no MongoDB")
    void shouldIgnoreOutdatedUpdateEvent() {
        String titleId = "01950000-0000-7000-8000-000000000201";
        Instant newer = Instant.parse("2026-12-04T15:30:00Z");
        Instant older = Instant.parse("2026-12-04T15:20:00Z");

        TitleDocument existing = TitleDocument.createFrom(buildPayload(titleId, "Versão Mais Nova", newer).toSnapshot(), newer);
        TitleUpdatedEvent outdatedEvent = new TitleUpdatedEvent("evt-old", older, buildPayload(titleId, "Versão Antiga", older));

        when(titleRepository.findById(titleId)).thenReturn(Mono.just(existing));

        StepVerifier.create(catalogSyncService.processEvent(outdatedEvent))
                .verifyComplete();

        verify(titleRepository, never()).save(any());
        verify(redisTemplate, never()).delete(any(String[].class));
    }

    @Test
    @DisplayName("Deve remover título do MongoDB ao receber TITLE_DELETED válido")
    void shouldDeleteTitleWhenEventIsValid() {
        String titleId = "01950000-0000-7000-8000-000000000201";
        Instant t1 = Instant.parse("2026-12-04T15:20:00Z");
        Instant t2 = Instant.parse("2026-12-04T15:30:00Z");

        TitleDocument existing = TitleDocument.createFrom(buildPayload(titleId, "Oppenheimer", t1).toSnapshot(), t1);
        TitleDeletedEvent deleteEvent = new TitleDeletedEvent("evt-del", titleId, t2);

        when(titleRepository.findById(titleId)).thenReturn(Mono.just(existing));
        when(titleRepository.deleteById(titleId)).thenReturn(Mono.empty());
        when(redisTemplate.delete(any(String[].class))).thenReturn(Mono.just(1L));

        StepVerifier.create(catalogSyncService.processEvent(deleteEvent))
                .verifyComplete();

        verify(titleRepository).deleteById(titleId);
    }

    private TitlePayload buildPayload(String id, String localizedTitle, Instant timestamp) {
        return new TitlePayload(
                id, "Oppenheimer", localizedTitle, "Sinopse",
                TitleType.MOVIE, "FINISHED", "AGE_16", 180,
                LocalDate.of(2023, 7, 21), "https://catalogo.com", "https://catalogo.com",
                List.of(), List.of(), List.of(),
                null, null, null,
                timestamp, timestamp, null, "user-1", "user-1"
        );
    }
}
