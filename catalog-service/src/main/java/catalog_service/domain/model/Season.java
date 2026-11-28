package catalog_service.domain.model;

import catalog_service.domain.exception.DomainException;
import catalog_service.domain.exception.ResourceNotFoundException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

public class Season {
    private final UUID id;
    private int seasonNumber;
    private String title;
    private LocalDate releaseDate;
    private String posterUrl;
    private final List<Episode> episodes;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    private Season(UUID id, int seasonNumber, String title, LocalDate releaseDate, String posterUrl,
                   List<Episode> episodes, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        if (id == null) throw new DomainException("ID da temporada é obrigatório.");
        if (seasonNumber <= 0) throw new DomainException("Número da temporada deve ser maior que zero.");

        this.id = id;
        this.seasonNumber = seasonNumber;
        this.title = title;
        this.releaseDate = releaseDate;
        this.posterUrl = posterUrl;
        this.episodes = episodes != null ? new ArrayList<>(episodes) : new ArrayList<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Season create(UUID id, int seasonNumber, String title, LocalDate releaseDate, String posterUrl) {
        Instant now = Instant.now();
        return new Season(id, seasonNumber, title, releaseDate, posterUrl, List.of(), now, now, null);
    }

    public static Season reconstitute(UUID id, int seasonNumber, String title, LocalDate releaseDate,
                                      String posterUrl, List<Episode> episodes, Instant createdAt,
                                      Instant updatedAt, Instant deletedAt) {
        return new Season(id, seasonNumber, title, releaseDate, posterUrl, episodes, createdAt, updatedAt, deletedAt);
    }

    public void addEpisode(Episode episode) {
        ensureActive();
        boolean duplicate = episodes.stream()
                .filter(e -> !e.isDeleted())
                .anyMatch(e -> e.getEpisodeNumber() == episode.getEpisodeNumber());

        if (duplicate) {
            throw new DomainException("Já existe um episódio ativo com o número" + episode.getEpisodeNumber() + " nesta temporada.");
        }
        this.episodes.add(episode);
        this.updatedAt = Instant.now();
    }

    public int totalDurationInMinutes() {
        return episodes.stream()
                .filter(e -> !e.isDeleted())
                .mapToInt(e -> e.getDuration().minutes())
                .sum();
    }

    public void delete() {
        ensureActive();
        Instant now = Instant.now();
        this.deletedAt = now;
        this.updatedAt = now;
        this.episodes.stream().filter(e -> !e.isDeleted()).forEach(Episode::delete);
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private void ensureActive() {
        if (isDeleted()) throw new DomainException("Não é possível alterar uma temporada excluída.");
    }

    public void removeEpisode(UUID episodeId) {
        ensureActive();
        Episode episode = episodes.stream()
                .filter(e -> !e.isDeleted() && e.getId().equals(episodeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Episódio não encontrado nesta temporada."));

        episode.delete();
        this.updatedAt = Instant.now();
    }

    public void updateDetails(int seasonNumber, String title, LocalDate releaseDate, String posterUrl) {
        ensureActive();
        if (seasonNumber <= 0) throw new DomainException("Número da temporada deve ser maior que zero.");
        this.seasonNumber = seasonNumber;
        this.title = title;
        this.releaseDate = releaseDate;
        this.posterUrl = posterUrl;
        this.updatedAt = Instant.now();
    }

    public Episode findActiveEpisode(UUID episodeId) {
        return episodes.stream()
                .filter(e -> !e.isDeleted() && e.getId().equals(episodeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Episódio não encontrado nesta temporada."));
    }

    // Getters
    public UUID getId() { return id; }
    public int getSeasonNumber() { return seasonNumber; }
    public String getTitle() { return title; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public String getPosterUrl() { return posterUrl; }
    public List<Episode> getEpisodes() { return Collections.unmodifiableList(episodes); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
