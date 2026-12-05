package search.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import search.dto.request.SearchFilterRequest;
import search.dto.response.SearchPageResponse;
import search.dto.response.TitleDetailResponse;
import search.dto.response.TitleSummaryResponse;
import search.exception.TitleNotFoundException;
import search.mapper.TitleMapper;
import search.model.TitleDocument;
import search.service.TitleSearchQueryBuilder;
import tools.jackson.core.type.TypeReference;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchQueryService {

    private static final String SEARCH_CACHE_PREFIX = "search:query:";
    private static final String TITLE_CACHE_PREFIX = "search:title:";
    private static final String TRENDING_CACHE_KEY = "search:trending:top10";
    private static final String AUTOCOMPLETE_CACHE_PREFIX = "search:autocomplete:";

    private static final Duration SEARCH_CACHE_TTL = Duration.ofMinutes(2);
    private static final Duration TITLE_CACHE_TTL = Duration.ofMinutes(15);
    private static final Duration TRENDING_CACHE_TTL = Duration.ofMinutes(5);
    private static final Duration AUTOCOMPLETE_CACHE_TTL = Duration.ofMinutes(10);

    private final ReactiveMongoTemplate mongoTemplate;
    private final TitleSearchQueryBuilder queryBuilder;
    private final ResilientCacheService cacheService;
    private final TitleMapper titleMapper;

    public Mono<SearchPageResponse<TitleSummaryResponse>> search(SearchFilterRequest filter) {
        String cacheKey = buildSearchCacheKey(filter);

        return cacheService.get(cacheKey, new TypeReference<SearchPageResponse<TitleSummaryResponse>>() {})
                .switchIfEmpty(Mono.defer(() -> executeSearchAndCache(filter, cacheKey)));
    }

    public Mono<TitleDetailResponse> findById(String titleId) {
        String cacheKey = TITLE_CACHE_PREFIX + titleId;

        return cacheService.get(cacheKey, TitleDetailResponse.class)
                .switchIfEmpty(Mono.defer(() -> mongoTemplate.findById(titleId, TitleDocument.class)
                        .switchIfEmpty(Mono.error(new TitleNotFoundException(titleId)))
                        .map(titleMapper::toDetailResponse)
                        .flatMap(detail -> cacheService.put(cacheKey, detail, TITLE_CACHE_TTL).thenReturn(detail))))
                .doOnSuccess(detail -> incrementPopularityAsync(titleId));
    }

    public Flux<TitleSummaryResponse> getTrendingTop10() {
        return cacheService.get(TRENDING_CACHE_KEY, new TypeReference<List<TitleSummaryResponse>>() {})
                .flatMapMany(Flux::fromIterable)
                .switchIfEmpty(Flux.defer(() -> mongoTemplate.find(queryBuilder.buildTrendingQuery(10), TitleDocument.class)
                        .map(titleMapper::toSummaryResponse)
                        .collectList()
                        .flatMap(list -> cacheService.put(TRENDING_CACHE_KEY, list, TRENDING_CACHE_TTL).thenReturn(list))
                        .flatMapMany(Flux::fromIterable)));
    }

    public Flux<String> autocomplete(String prefix) {
        if (prefix == null || prefix.trim().length() < 2) {
            return Flux.empty();
        }

        String cleanPrefix = prefix.trim();
        String cacheKey = AUTOCOMPLETE_CACHE_PREFIX + cleanPrefix.toLowerCase(Locale.ROOT);

        return cacheService.get(cacheKey, new TypeReference<List<String>>() {})
                .flatMapMany(Flux::fromIterable)
                .switchIfEmpty(Flux.defer(() -> mongoTemplate.find(queryBuilder.buildAutocompleteQuery(cleanPrefix, 8), TitleDocument.class)
                        .map(TitleDocument::getLocalizedTitle)
                        .distinct()
                        .collectList()
                        .flatMap(list -> cacheService.put(cacheKey, list, AUTOCOMPLETE_CACHE_TTL).thenReturn(list))
                        .flatMapMany(Flux::fromIterable)));
    }

    private Mono<SearchPageResponse<TitleSummaryResponse>> executeSearchAndCache(SearchFilterRequest filter, String cacheKey) {
        Pageable pageable = PageRequest.of(filter.page(), filter.size());
        Query dataQuery = queryBuilder.buildDataQuery(filter, pageable);

        return mongoTemplate.find(dataQuery, TitleDocument.class)
                .map(titleMapper::toSummaryResponse)
                .collectList()
                .flatMap(content -> resolveTotalElements(filter, content.size())
                        .map(total -> SearchPageResponse.of(content, filter.page(), filter.size(), total)))
                .flatMap(pageResponse -> cacheService.put(cacheKey, pageResponse, SEARCH_CACHE_TTL).thenReturn(pageResponse));
    }

    /**
     * Evita a query extra de count() quando a página atual não atingiu o limite máximo de itens.
     */
    private Mono<Long> resolveTotalElements(SearchFilterRequest filter, int fetchedSize) {
        if (fetchedSize < filter.size() && (filter.page() == 0 || fetchedSize > 0)) {
            long exactTotal = ((long) filter.page() * filter.size()) + fetchedSize;
            return Mono.just(exactTotal);
        }
        return mongoTemplate.count(queryBuilder.buildCountQuery(filter), TitleDocument.class);
    }

    private void incrementPopularityAsync(String titleId) {
        Query query = Query.query(Criteria.where("_id").is(titleId));
        Update update = new Update().inc("searchPopularityCount", 1L);

        mongoTemplate.updateFirst(query, update, TitleDocument.class)
                .doOnError(ex -> log.warn("Falha ao incrementar popularidade do título {}: {}", titleId, ex.getMessage()))
                .subscribe();
    }

    private String buildSearchCacheKey(SearchFilterRequest filter) {
        return SEARCH_CACHE_PREFIX + String.join(":",
                String.valueOf(filter.query()).trim().toLowerCase(Locale.ROOT),
                String.valueOf(filter.type()),
                String.valueOf(filter.genreSlug()).trim().toLowerCase(Locale.ROOT),
                String.valueOf(filter.ageRating()).trim().toUpperCase(Locale.ROOT),
                String.valueOf(filter.releaseYearFrom()),
                String.valueOf(filter.releaseYearTo()),
                String.valueOf(filter.sortBy()),
                String.valueOf(filter.page()),
                String.valueOf(filter.size())
        );
    }
}
