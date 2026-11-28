package catalog_service.domain.model;

import catalog_service.domain.exception.DomainException;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

public class Episode {
    private final UUID id;
    private int episodeNumber;
    private String title;
    private String synopsis;
    private Duration duration;
    private LocalDate releaseDate;
    private String thumbnailUrl;
    private final List<Credit> credits;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    private Episode(UUID id, int episodeNumber, String title, String synopsis, Duration duration,
                    LocalDate releaseDate, String thumbnailUrl, List<Credit> credits,
                    Instant createdAt, Instant updatedAt, Instant deletedAt) {
        if (id == null) throw new DomainException("ID do episódio é obrigatório.");
        if (episodeNumber <= 0) throw new DomainException("Número do episódio deve ser maior que zero.");
        if (title == null || title.isBlank()) throw new DomainException("Título do episódio é obrigatório.");
        if (duration == null) throw new DomainException("Duração do episódio é obrigatória.");

        this.id = id;
        this.episodeNumber = episodeNumber;
        this.title = title.trim();
        this.synopsis = synopsis;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.thumbnailUrl = thumbnailUrl;
        this.credits = credits != null ? new ArrayList<>(credits) : new ArrayList<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Episode create(UUID id, int episodeNumber, String title, String synopsis,
                                 Duration duration, LocalDate releaseDate, String thumbnailUrl,
                                 List<Credit> credits) {
        Instant now = Instant.now();
        return new Episode(id, episodeNumber, title, synopsis, duration, releaseDate, thumbnailUrl, credits, now, now, null);
    }

    public static Episode reconstitute(UUID id, int episodeNumber, String title, String synopsis,
                                       Duration duration, LocalDate releaseDate, String thumbnailUrl,
                                       List<Credit> credits, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        return new Episode(id, episodeNumber, title, synopsis, duration, releaseDate, thumbnailUrl, credits, createdAt, updatedAt, deletedAt);
    }

    public void update(int episodeNumber, String title, String synopsis, Duration duration,
                       LocalDate releaseDate, String thumbnailUrl, List<Credit> newCredits) {
        ensureActive();
        if (episodeNumber <= 0) throw new DomainException("Número do episódio deve ser maior que zero.");
        if (title == null || title.isBlank()) throw new DomainException("Título do episódio é obrigatório.");
        if (duration == null) throw new DomainException("Duração do episódio é obrigatória.");

        this.episodeNumber = episodeNumber;
        this.title = title.trim();
        this.synopsis = synopsis;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.thumbnailUrl = thumbnailUrl;
        this.credits.clear();
        if (newCredits != null) this.credits.addAll(newCredits);
        this.updatedAt = Instant.now();
    }

    public void delete() {
        ensureActive();
        this.deletedAt = Instant.now();
        this.updatedAt = this.deletedAt;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private void ensureActive() {
        if (isDeleted()) throw new DomainException("Não é possível alterar um episódio excluído.");
    }

    // Getters
    public UUID getId() { return id; }
    public int getEpisodeNumber() { return episodeNumber; }
    public String getTitle() { return title; }
    public String getSynopsis() { return synopsis; }
    public Duration getDuration() { return duration; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public List<Credit> getCredits() { return Collections.unmodifiableList(credits); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
