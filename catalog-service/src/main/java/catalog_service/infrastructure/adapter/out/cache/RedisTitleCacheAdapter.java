package catalog_service.infrastructure.adapter.out.cache;

import catalog_service.application.port.TitleCachePort;
import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RedisTitleCacheAdapter implements TitleCachePort {

    private static final Logger log = LoggerFactory.getLogger(RedisTitleCacheAdapter.class);
    private static final String KEY_PREFIX = "catalog:title:v2:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final java.time.Duration ttl;

    public RedisTitleCacheAdapter(StringRedisTemplate redisTemplate,
                                  ObjectMapper objectMapper,
                                  @Value("${app.cache.title-ttl-minutes:30}") long ttlMinutes) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.ttl = java.time.Duration.ofMinutes(ttlMinutes);
    }

    @Override
    public Optional<Title> get(UUID titleId) {
        try {
            String json = redisTemplate.opsForValue().get(key(titleId));
            if (json == null || json.isBlank()) {
                return Optional.empty();
            }
            CachedTitleSnapshot snapshot = objectMapper.readValue(json, CachedTitleSnapshot.class);
            return Optional.of(snapshot.toDomain());
        } catch (Exception ex) {
            // Resiliência: se o Redis falhar, loga o aviso e deixa o UseCase buscar no PostgreSQL
            log.warn("Falha ao ler título {} do cache Redis. Seguindo com fallback para o banco.", titleId, ex);
            return Optional.empty();
        }
    }

    @Override
    public void put(Title title) {
        try {
            String json = objectMapper.writeValueAsString(CachedTitleSnapshot.fromDomain(title));
            redisTemplate.opsForValue().set(key(title.getId()), json, ttl);
        } catch (Exception ex) {
            log.warn("Falha ao gravar título {} no cache Redis.", title.getId(), ex);
        }
    }

    @Override
    public void evict(UUID titleId) {
        try {
            redisTemplate.delete(key(titleId));
        } catch (Exception ex) {
            log.warn("Falha ao invalidar cache Redis para o título {}.", titleId, ex);
        }
    }

    private String key(UUID titleId) {
        return KEY_PREFIX + titleId;
    }

    // --- Snapshots Imutáveis (Records) para Serialização JSON no Redis ---

    private record CachedTitleSnapshot(
            UUID id,
            String originalTitle,
            String localizedTitle,
            String synopsis,
            MediaType type,
            MediaStatus status,
            AgeRating ageRating,
            Integer durationInMinutes,
            LocalDate releaseDate,
            String posterUrl,
            String bannerUrl,
            List<CachedGenre> genres,
            List<CachedSeason> seasons,
            List<CachedCredit> credits,
            Instant createdAt,
            Instant updatedAt,
            String createdBy,
            String updatedBy
    ) {
        static CachedTitleSnapshot fromDomain(Title t) {
            return new CachedTitleSnapshot(
                    t.getId(),
                    t.getOriginalTitle(),
                    t.getLocalizedTitle(),
                    t.getSynopsis(),
                    t.getType(),
                    t.getStatus(),
                    t.getAgeRating(),
                    t.getDuration() != null ? t.getDuration().minutes() : null,
                    t.getReleaseDate(),
                    t.getPosterUrl(),
                    t.getBannerUrl(),
                    t.getGenres().stream().map(g -> new CachedGenre(g.id(), g.name(), g.slug())).toList(),
                    t.getSeasons().stream().map(CachedSeason::fromDomain).toList(),
                    t.getCredits().stream().map(CachedCredit::fromDomain).toList(),
                    t.getCreatedAt(),
                    t.getUpdatedAt(),
                    t.getCreatedBy(),
                    t.getUpdatedBy()

            );
        }

        Title toDomain() {
            Set<Genre> domainGenres = genres.stream()
                    .map(g -> new Genre(g.id(), g.name(), g.slug()))
                    .collect(Collectors.toSet());

            return Title.reconstitute(
                    id,
                    originalTitle,
                    localizedTitle,
                    synopsis,
                    type,
                    status,
                    ageRating,
                    durationInMinutes != null ? Duration.ofMinutes(durationInMinutes) : null,
                    releaseDate,
                    posterUrl,
                    bannerUrl,
                    domainGenres,
                    seasons.stream().map(CachedSeason::toDomain).toList(),
                    credits.stream().map(CachedCredit::toDomain).toList(),
                    createdAt,
                    updatedAt,
                    null,
                    createdBy,
                    updatedBy
            );
        }
    }

    private record CachedGenre(UUID id, String name, String slug) {}

    private record CachedCredit(
            UUID id, UUID personId, String personName, CreditRole role, String characterName, int displayOrder
    ) {
        static CachedCredit fromDomain(Credit c) {
            return new CachedCredit(c.id(), c.personId(), c.personName(), c.role(), c.characterName(), c.displayOrder());
        }

        Credit toDomain() {
            return new Credit(id, personId, personName, role, characterName, displayOrder);
        }
    }

    private record CachedSeason(
            UUID id, int seasonNumber, String title, LocalDate releaseDate, String posterUrl,
            List<CachedEpisode> episodes, Instant createdAt, Instant updatedAt
    ) {
        static CachedSeason fromDomain(Season s) {
            return new CachedSeason(
                    s.getId(), s.getSeasonNumber(), s.getTitle(), s.getReleaseDate(), s.getPosterUrl(),
                    s.getEpisodes().stream().map(CachedEpisode::fromDomain).toList(),
                    s.getCreatedAt(), s.getUpdatedAt()
            );
        }

        Season toDomain() {
            return Season.reconstitute(
                    id, seasonNumber, title, releaseDate, posterUrl,
                    episodes.stream().map(CachedEpisode::toDomain).toList(),
                    createdAt, updatedAt, null
            );
        }
    }

    private record CachedEpisode(
            UUID id, int episodeNumber, String title, String synopsis, int durationInMinutes,
            LocalDate releaseDate, String thumbnailUrl, List<CachedCredit> credits,
            Instant createdAt, Instant updatedAt
    ) {
        static CachedEpisode fromDomain(Episode e) {
            return new CachedEpisode(
                    e.getId(), e.getEpisodeNumber(), e.getTitle(), e.getSynopsis(), e.getDuration().minutes(),
                    e.getReleaseDate(), e.getThumbnailUrl(),
                    e.getCredits().stream().map(CachedCredit::fromDomain).toList(),
                    e.getCreatedAt(), e.getUpdatedAt()
            );
        }

        Episode toDomain() {
            return Episode.reconstitute(
                    id, episodeNumber, title, synopsis, Duration.ofMinutes(durationInMinutes),
                    releaseDate, thumbnailUrl,
                    credits.stream().map(CachedCredit::toDomain).toList(),
                    createdAt, updatedAt, null
            );
        }
    }
}
