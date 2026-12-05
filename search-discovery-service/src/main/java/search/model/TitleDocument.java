package search.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Document(collection = "titles")
public class TitleDocument {

    @Id
    private String id;

    @TextIndexed(weight = 10)
    private String localizedTitle;

    @TextIndexed(weight = 8)
    private String originalTitle;

    @TextIndexed(weight = 2)
    private String synopsis;

    private TitleType type;
    private String status;
    private String ageRating;
    private Integer durationInMinutes;
    private LocalDate releaseDate;
    private String posterUrl;
    private String bannerUrl;

    private List<GenreItem> genres = List.of();
    private List<SeasonItem> seasons = List.of();
    private List<CreditItem> credits = List.of();

    @TextIndexed(weight = 5)
    private List<String> searchableParticipants = List.of();

    // Campos consolidados futuramente pelo Catalog (via Score Aggregator) - nulos por padrão
    private Double averageRating;
    private Long totalVotes;
    private Double averageRatingRecent;

    // Métricas internas exclusivas do Search & Discovery Service
    private Long searchPopularityCount;

    // Auditoria e controle de idempotência temporal
    private Instant catalogCreatedAt;
    private Instant catalogUpdatedAt;
    private Instant lastCatalogEventAt;

    public static TitleDocument createFrom(CatalogTitleSnapshot snapshot, Instant eventOccurredAt) {
        Objects.requireNonNull(snapshot, "CatalogTitleSnapshot não pode ser nulo");
        Objects.requireNonNull(eventOccurredAt, "eventOccurredAt não pode ser nulo");

        TitleDocument document = new TitleDocument();
        document.id = snapshot.id();
        document.searchPopularityCount = 0L;
        document.applySnapshot(snapshot, eventOccurredAt);
        return document;
    }

    public void syncWithCatalog(CatalogTitleSnapshot snapshot, Instant eventOccurredAt) {
        Objects.requireNonNull(snapshot, "CatalogTitleSnapshot não pode ser nulo");
        Objects.requireNonNull(eventOccurredAt, "eventOccurredAt não pode ser nulo");

        if (isEventOutdated(eventOccurredAt)) {
            return;
        }
        applySnapshot(snapshot, eventOccurredAt);
    }

    public boolean isEventOutdated(Instant eventOccurredAt) {
        return this.lastCatalogEventAt != null && eventOccurredAt.isBefore(this.lastCatalogEventAt);
    }

    public void incrementSearchPopularity() {
        this.searchPopularityCount = (this.searchPopularityCount == null ? 0L : this.searchPopularityCount) + 1L;
    }

    private void applySnapshot(CatalogTitleSnapshot snapshot, Instant eventOccurredAt) {
        this.originalTitle = snapshot.originalTitle();
        this.localizedTitle = snapshot.localizedTitle();
        this.synopsis = snapshot.synopsis();
        this.type = snapshot.type();
        this.status = snapshot.status();
        this.ageRating = snapshot.ageRating();
        this.durationInMinutes = snapshot.durationInMinutes();
        this.releaseDate = snapshot.releaseDate();
        this.posterUrl = snapshot.posterUrl();
        this.bannerUrl = snapshot.bannerUrl();

        this.genres = snapshot.genres() != null ? List.copyOf(snapshot.genres()) : List.of();
        this.credits = snapshot.credits() != null ? List.copyOf(snapshot.credits()) : List.of();
        this.seasons = snapshot.activeSeasons() != null ? List.copyOf(snapshot.activeSeasons()) : List.of();
        this.searchableParticipants = extractAllParticipantNames(this.credits, this.seasons);

        // Quando o Catalog passar a enviar esses campos, serão preenchidos; até lá permanecem null
        this.averageRating = snapshot.averageRating();
        this.totalVotes = snapshot.totalVotes();
        this.averageRatingRecent = snapshot.averageRatingRecent();

        this.catalogCreatedAt = snapshot.createdAt();
        this.catalogUpdatedAt = snapshot.updatedAt();
        this.lastCatalogEventAt = eventOccurredAt;
    }

    private List<String> extractAllParticipantNames(List<CreditItem> titleCredits, List<SeasonItem> activeSeasons) {
        Set<String> names = new LinkedHashSet<>();
        titleCredits.stream()
                .map(CreditItem::personName)
                .filter(Objects::nonNull)
                .forEach(names::add);

        activeSeasons.stream()
                .flatMap(season -> season.episodes().stream())
                .flatMap(episode -> episode.credits().stream())
                .map(CreditItem::personName)
                .filter(Objects::nonNull)
                .forEach(names::add);

        return new ArrayList<>(names);
    }

    /**
     * Objeto de transferência interno do domínio para desacoplar a entidade do formato JSON do Kafka.
     */
    public record CatalogTitleSnapshot(
            String id,
            String originalTitle,
            String localizedTitle,
            String synopsis,
            TitleType type,
            String status,
            String ageRating,
            Integer durationInMinutes,
            LocalDate releaseDate,
            String posterUrl,
            String bannerUrl,
            List<GenreItem> genres,
            List<SeasonItem> activeSeasons,
            List<CreditItem> credits,
            Double averageRating,
            Long totalVotes,
            Double averageRatingRecent,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
