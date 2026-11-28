package catalog_service.domain.model;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.event.TitleCreatedEvent;
import catalog_service.domain.event.TitleDeletedEvent;
import catalog_service.domain.event.TitleDomainEvent;
import catalog_service.domain.event.TitleUpdatedEvent;
import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class Title {
    private final UUID id;
    private String originalTitle;
    private String localizedTitle;
    private String synopsis;
    private MediaType type;
    private MediaStatus status;
    private AgeRating ageRating;
    private Duration duration; // Obrigatório para MOVIE; opcional para SERIES/ANIME
    private LocalDate releaseDate;
    private String posterUrl;
    private String bannerUrl;
    private final Set<Genre> genres;
    private final List<Season> seasons;
    private final List<Credit> credits;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
    private final String createdBy;
    private String updatedBy;

    private final List<TitleDomainEvent> domainEvents = new ArrayList<>();

    private Title(UUID id, String originalTitle, String localizedTitle, String synopsis,
                  MediaType type, MediaStatus status, AgeRating ageRating, Duration duration,
                  LocalDate releaseDate, String posterUrl, String bannerUrl, Set<Genre> genres,
                  List<Season> seasons, List<Credit> credits, Instant createdAt,
                  Instant updatedAt, Instant deletedAt, String createdBy, String updatedBy) {
        validateInvariants(id, originalTitle, type, status, ageRating, duration, genres, seasons);

        this.id = id;
        this.originalTitle = originalTitle.trim();
        this.localizedTitle = localizedTitle != null ? localizedTitle.trim() : null;
        this.synopsis = synopsis;
        this.type = type;
        this.status = status;
        this.ageRating = ageRating;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.posterUrl = posterUrl;
        this.bannerUrl = bannerUrl;
        this.genres = new HashSet<>(genres);
        this.seasons = seasons != null ? new ArrayList<>(seasons) : new ArrayList<>();
        this.credits = credits != null ? new ArrayList<>(credits) : new ArrayList<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    public static Title create(UUID id, String originalTitle, String localizedTitle, String synopsis,
                               MediaType type, MediaStatus status, AgeRating ageRating, Duration duration,
                               LocalDate releaseDate, String posterUrl, String bannerUrl,
                               Set<Genre> genres, List<Credit> credits, String actorId,
                               Supplier<UUID> eventIdGenerator) {
        Instant now = Instant.now();
        Title title = new Title(
                id, originalTitle, localizedTitle, synopsis, type, status, ageRating,
                duration, releaseDate, posterUrl, bannerUrl, genres, List.of(), credits,
                now, now, null, actorId, actorId
        );

        title.registerEvent(new TitleCreatedEvent(
                eventIdGenerator.get(),
                title.id,
                title.originalTitle,
                title.localizedTitle,
                title.type,
                title.status,
                title.ageRating,
                title.effectiveDurationInMinutes(),
                title.releaseDate,
                title.posterUrl,
                title.genreSlugs(),
                now
        ));

        return title;
    }

    public static Title reconstitute(UUID id, String originalTitle, String localizedTitle, String synopsis,
                                     MediaType type, MediaStatus status, AgeRating ageRating, Duration duration,
                                     LocalDate releaseDate, String posterUrl, String bannerUrl, Set<Genre> genres,
                                     List<Season> seasons, List<Credit> credits, Instant createdAt,
                                     Instant updatedAt, Instant deletedAt, String createdBy, String updatedBy) {
        return new Title(
                id, originalTitle, localizedTitle, synopsis, type, status, ageRating,
                duration, releaseDate, posterUrl, bannerUrl, genres, seasons, credits,
                createdAt, updatedAt, deletedAt, createdBy, updatedBy
        );
    }

    public void update(String originalTitle, String localizedTitle, String synopsis,
                       MediaStatus status, AgeRating ageRating, Duration duration,
                       LocalDate releaseDate, String posterUrl, String bannerUrl,
                       Set<Genre> genres, List<Credit> newCredits, String updatedBy,
                       Supplier<UUID> eventIdGenerator) {
        ensureActive();
        validateInvariants(this.id, originalTitle, this.type, status, ageRating, duration, genres, this.seasons);

        this.originalTitle = originalTitle.trim();
        this.localizedTitle = localizedTitle != null ? localizedTitle.trim() : null;
        this.synopsis = synopsis;
        this.status = status;
        this.ageRating = ageRating;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.posterUrl = posterUrl;
        this.bannerUrl = bannerUrl;

        this.genres.clear();
        this.genres.addAll(genres);

        this.credits.clear();
        if (newCredits != null) this.credits.addAll(newCredits);

        this.updatedAt = Instant.now();
        this.updatedBy = updatedBy;

        registerEvent(new TitleUpdatedEvent(
                eventIdGenerator.get(),
                this.id,
                this.originalTitle,
                this.localizedTitle,
                this.type,
                this.status,
                this.ageRating,
                this.effectiveDurationInMinutes(),
                this.releaseDate,
                this.posterUrl,
                this.genreSlugs(),
                this.updatedAt
        ));
    }

    public void addSeason(Season season) {
        ensureActive();
        if (!this.type.supportsSeasons()) {
            throw new DomainException("O tipo " + this.type + " não suporta temporadas.");
        }
        boolean duplicate = seasons.stream()
                .filter(s -> !s.isDeleted())
                .anyMatch(s -> s.getSeasonNumber() == season.getSeasonNumber());

        if (duplicate) {
            throw new DomainException("Temporada " + season.getSeasonNumber() + " já existe neste título.");
        }
        this.seasons.add(season);
        this.updatedAt = Instant.now();
    }

    public void delete(String updatedBy, Supplier<UUID> eventIdGenerator) {
        ensureActive();
        Instant now = Instant.now();
        this.deletedAt = now;
        this.updatedAt = now;
        this.updatedBy = updatedBy;
        this.seasons.stream().filter(s -> !s.isDeleted()).forEach(Season::delete);

        registerEvent(new TitleDeletedEvent(eventIdGenerator.get(), this.id, now));
    }

    public Integer effectiveDurationInMinutes() {
        if (duration != null) return duration.minutes();
        int seasonsTotal = seasons.stream()
                .filter(s -> !s.isDeleted())
                .mapToInt(Season::totalDurationInMinutes)
                .sum();
        return seasonsTotal > 0 ? seasonsTotal : null;
    }

    public List<TitleDomainEvent> pullDomainEvents() {
        List<TitleDomainEvent> events = List.copyOf(this.domainEvents);
        this.domainEvents.clear();
        return events;
    }

    private void registerEvent(TitleDomainEvent event) {
        this.domainEvents.add(event);
    }

    private Set<String> genreSlugs() {
        return genres.stream().map(Genre::slug).collect(Collectors.toUnmodifiableSet());
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private void ensureActive() {
        if (isDeleted()) throw new DomainException("Título já foi excluído.");
    }

    private static void validateInvariants(UUID id, String originalTitle, MediaType type,
                                           MediaStatus status, AgeRating ageRating, Duration duration,
                                           Set<Genre> genres, List<Season> seasons) {

        if (id == null) throw new DomainException("ID do título é obrigatório.");

        if (originalTitle == null || originalTitle.isBlank()) {
            throw new DomainException("Título original é obrigatório.");
        }
        if (type == null || status == null || ageRating == null) {
            throw new DomainException("Tipo, status e classificação indicativa são obrigatórios.");
        }
        if (genres == null || genres.isEmpty()) {
            throw new DomainException("O título deve possuir ao menos um gênero.");
        }
        if (type == MediaType.MOVIE && duration == null) {
            throw new DomainException("Filmes devem possuir tempo de duração definido.");
        }
        if (!type.supportsSeasons() && seasons != null && !seasons.isEmpty()) {
            throw new DomainException("O tipo " + type + " não pode conter temporadas.");
        }
    }

    public void removeSeason(UUID seasonId) {
        ensureActive();
        Season season = seasons.stream()
                .filter(s -> !s.isDeleted() && s.getId().equals(seasonId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Temporada não encontrada neste título."));

        season.delete();
        this.updatedAt = Instant.now();
    }

    public void removeEpisode(UUID seasonId, UUID episodeId) {
        ensureActive();
        Season season = seasons.stream()
                .filter(s -> !s.isDeleted() && s.getId().equals(seasonId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Temporada não encontrada neste título."));

        season.removeEpisode(episodeId);
        this.updatedAt = Instant.now();
    }

    public Season findActiveSeason(UUID seasonId) {
        return seasons.stream()
                .filter(s -> !s.isDeleted() && s.getId().equals(seasonId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Temporada não encontrada neste título."));
    }

    public void updateSeason(UUID seasonId, int seasonNumber, String title, LocalDate releaseDate, String posterUrl) {
        ensureActive();
        Season target = findActiveSeason(seasonId);

        boolean duplicate = seasons.stream()
                .filter(s -> !s.isDeleted() && !s.getId().equals(seasonId))
                .anyMatch(s -> s.getSeasonNumber() == seasonNumber);
        if (duplicate) {
            throw new DomainException("Já existe outra temporada com o número " + seasonNumber + ".");
        }

        target.updateDetails(seasonNumber, title, releaseDate, posterUrl);
        this.updatedAt = Instant.now();
    }

    public Episode addEpisodeToSeason(UUID seasonId, Episode episode) {
        ensureActive();
        Season target = findActiveSeason(seasonId);
        target.addEpisode(episode);
        this.updatedAt = Instant.now();
        return episode;
    }

    public Episode updateEpisodeInSeason(UUID seasonId, UUID episodeId, int episodeNumber, String title,
                                         String synopsis, Duration duration, LocalDate releaseDate,
                                         String thumbnailUrl, List<Credit> newCredits) {
        ensureActive();
        Season season = findActiveSeason(seasonId);
        Episode episode = season.findActiveEpisode(episodeId);

        boolean duplicate = season.getEpisodes().stream()
                .filter(e -> !e.isDeleted() && !e.getId().equals(episodeId))
                .anyMatch(e -> e.getEpisodeNumber() == episodeNumber);
        if (duplicate) {
            throw new DomainException("Já existe outro episódio com o número " + episodeNumber + " nesta temporada.");
        }

        episode.update(episodeNumber, title, synopsis, duration, releaseDate, thumbnailUrl, newCredits);
        this.updatedAt = Instant.now();
        return episode;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public String getLocalizedTitle() {
        return localizedTitle;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public MediaType getType() {
        return type;
    }

    public MediaStatus getStatus() {
        return status;
    }

    public AgeRating getAgeRating() {
        return ageRating;
    }

    public Duration getDuration() {
        return duration;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public Set<Genre> getGenres() {
        return Collections.unmodifiableSet(genres);
    }

    public List<Season> getSeasons() {
        return Collections.unmodifiableList(seasons);
    }

    public List<Credit> getCredits() {
        return Collections.unmodifiableList(credits);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public String getCreatedBy() { return createdBy; }

    public String getUpdatedBy() { return updatedBy; }
}