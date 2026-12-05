package search.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import search.dto.event.*;
import search.model.TitleDocument;
import search.repository.TitleRepository;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogSyncService {

    private static final String TITLE_CACHE_PREFIX = "search:title:";
    private static final String TRENDING_CACHE_KEY = "search:trending:top10";

    private final TitleRepository titleRepository;
    private final ReactiveStringRedisTemplate redisTemplate;

    public Mono<Void> processEvent(CatalogTitleEvent event) {
        return switch (event) {
            case TitleCreatedEvent created -> upsertTitle(created.title(), created.occurredAt(), created.eventId());
            case TitleUpdatedEvent updated -> upsertTitle(updated.title(), updated.occurredAt(), updated.eventId());
            case TitleDeletedEvent deleted -> deleteTitle(deleted);
        };
    }

    private Mono<Void> upsertTitle(TitlePayload payload, Instant occurredAt, String eventId) {
        if (payload == null || payload.id() == null) {
            log.warn("Evento {} ignorado: payload ou id do título nulo.", eventId);
            return Mono.empty();
        }

        if (payload.deletedAt() != null) {
            log.info("Título {} recebido com deletedAt preenchido no evento {}. Removendo do índice.", payload.id(), eventId);
            return deleteByIdAndEvictCache(payload.id(), occurredAt, eventId);
        }

        TitleDocument.CatalogTitleSnapshot snapshot = payload.toSnapshot();

        return titleRepository.findById(payload.id())
                .flatMap(existing -> {
                    if (existing.isEventOutdated(occurredAt)) {
                        log.info("Evento {} ignorado para o título {}: timestamp {} é anterior ao último processado ({}).",
                                eventId, payload.id(), occurredAt, existing.getLastCatalogEventAt());
                        return Mono.just(false);
                    }
                    existing.syncWithCatalog(snapshot, occurredAt);
                    return titleRepository.save(existing).thenReturn(true);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    TitleDocument created = TitleDocument.createFrom(snapshot, occurredAt);
                    return titleRepository.save(created).thenReturn(true);
                }))
                .flatMap(wasPersisted -> {
                    if (Boolean.TRUE.equals(wasPersisted)) {
                        log.debug("Título {} sincronizado com sucesso (eventId={}).", payload.id(), eventId);
                        return evictTitleCaches(payload.id());
                    }
                    return Mono.empty();
                });
    }

    private Mono<Void> deleteTitle(TitleDeletedEvent event) {
        if (event.titleId() == null) {
            log.warn("Evento de exclusão {} ignorado: titleId nulo.", event.eventId());
            return Mono.empty();
        }
        return deleteByIdAndEvictCache(event.titleId(), event.occurredAt(), event.eventId());
    }

    private Mono<Void> deleteByIdAndEvictCache(String titleId, Instant occurredAt, String eventId) {
        return titleRepository.findById(titleId)
                .flatMap(existing -> {
                    if (existing.isEventOutdated(occurredAt)) {
                        log.info("Exclusão {} ignorada para o título {}: evento mais antigo que o estado atual.",
                                eventId, titleId);
                        return Mono.empty();
                    }
                    return titleRepository.deleteById(titleId)
                            .doOnSuccess(unused -> log.info("Título {} removido do índice de busca (eventId={}).", titleId, eventId));
                })
                .then(evictTitleCaches(titleId));
    }

    private Mono<Void> evictTitleCaches(String titleId) {
        List<String> keysToEvict = List.of(
                TITLE_CACHE_PREFIX + titleId,
                TRENDING_CACHE_KEY
        );

        return redisTemplate.delete(keysToEvict.toArray(String[]::new))
                .doOnSuccess(count -> log.debug("Cache invalidado no Redis para título {} ({} chaves removidas).", titleId, count))
                .onErrorResume(ex -> {
                    log.warn("Falha ao invalidar cache no Redis para o título {} (prosseguindo sem interromper o fluxo): {}",
                            titleId, ex.getMessage());
                    return Mono.just(0L);
                })
                .then();
    }
}
