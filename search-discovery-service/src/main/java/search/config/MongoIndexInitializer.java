package search.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.ReactiveIndexOperations;
import org.springframework.data.mongodb.core.index.TextIndexDefinition;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import search.model.TitleDocument;

@Slf4j
@Component
@RequiredArgsConstructor
public class MongoIndexInitializer {

    private final ReactiveMongoTemplate reactiveMongoTemplate;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeIndexes() {
        ReactiveIndexOperations indexOps = reactiveMongoTemplate.indexOps(TitleDocument.class);

        // 1. Text Index Ponderado para busca textual e relevância
        TextIndexDefinition textIndex = new TextIndexDefinition.TextIndexDefinitionBuilder()
                .named("idx_titles_fulltext")
                .withDefaultLanguage("portuguese")
                .onField("localizedTitle", 10F)
                .onField("originalTitle", 8F)
                .onField("searchableParticipants", 5F)
                .onField("genres.name", 4F)
                .onField("synopsis", 2F)
                .build();

        // 2. Compound Index seguindo a regra ESR (Equality -> Sort -> Range)
        Document esrDiscoveryKeys = new Document()
                .append("type", 1)                     // Equality
                .append("genres.slug", 1)              // Equality
                .append("searchPopularityCount", -1)   // Sort
                .append("averageRating", -1)           // Sort
                .append("releaseDate", -1);            // Range
        CompoundIndexDefinition esrDiscoveryIndex = (CompoundIndexDefinition) new CompoundIndexDefinition(esrDiscoveryKeys)
                .named("idx_titles_esr_discovery");

        // 3. Índice composto para ranking rápido (Trending / Top 10)
        Document trendingKeys = new Document()
                .append("searchPopularityCount", -1)
                .append("averageRatingRecent", -1);
        CompoundIndexDefinition trendingIndex = (CompoundIndexDefinition) new CompoundIndexDefinition(trendingKeys)
                .named("idx_titles_esr_trending");

        // 4. Índice ascendente para autocomplete por prefixo
        Index autocompleteIndex = new Index()
                .on("localizedTitle", Sort.Direction.ASC)
                .named("idx_titles_localized_asc");

        Flux.concat(
                        indexOps.createIndex(textIndex),
                        indexOps.createIndex(esrDiscoveryIndex),
                        indexOps.createIndex(trendingIndex),
                        indexOps.createIndex(autocompleteIndex)
                )
                .doOnNext(indexName -> log.info("Índice MongoDB verificado/criado com sucesso: {}", indexName))
                .doOnError(ex -> log.error("Erro ao criar índices no MongoDB: {}", ex.getMessage(), ex))
                .subscribe();
    }
}
