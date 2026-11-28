package catalog_service.infrastructure.adapter.out.persistence.mapper;

import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.model.Title;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import catalog_service.infrastructure.adapter.out.persistence.entity.*;
import jakarta.persistence.EntityManager;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(uses = {GenrePersistenceMapper.class})
public abstract class TitlePersistenceMapper {

    @Autowired
    protected GenrePersistenceMapper genreMapper;

    public TitleJpaEntity toEntity(Title domain, @Context EntityManager em) {
        TitleJpaEntity entity = new TitleJpaEntity();
        entity.setId(domain.getId());
        entity.setOriginalTitle(domain.getOriginalTitle());
        entity.setLocalizedTitle(domain.getLocalizedTitle());
        entity.setSynopsis(domain.getSynopsis());
        entity.setType(domain.getType());
        entity.setStatus(domain.getStatus());
        entity.setAgeRating(domain.getAgeRating());
        entity.setDurationInMinutes(domain.getDuration() != null ? domain.getDuration().minutes() : null);
        entity.setReleaseDate(domain.getReleaseDate());
        entity.setPosterUrl(domain.getPosterUrl());
        entity.setBannerUrl(domain.getBannerUrl());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        entity.setDeletedAt(domain.getDeletedAt());
        entity.setCreatedBy(domain.getCreatedBy());
        entity.setUpdatedBy(domain.getUpdatedBy());

        // Gêneros
        Set<GenreJpaEntity> genreEntities = domain.getGenres().stream()
                .map(g -> em.getReference(GenreJpaEntity.class, g.id()))
                .collect(Collectors.toSet());
        entity.setGenres(genreEntities);

        // Créditos do Título
        Set<CreditJpaEntity> titleCredits = domain.getCredits().stream()
                .map(c -> toCreditEntity(c, entity, null, em))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        entity.setCredits(titleCredits);

        // Temporadas e Episódios
        Set<SeasonJpaEntity> seasonEntities = domain.getSeasons().stream()
                .map(s -> toSeasonEntity(s, entity, em))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        entity.setSeasons(seasonEntities);

        return entity;
    }

    private SeasonJpaEntity toSeasonEntity(Season season, TitleJpaEntity titleEntity, EntityManager em) {
        SeasonJpaEntity sEntity = new SeasonJpaEntity();
        sEntity.setId(season.getId());
        sEntity.setTitleEntity(titleEntity);
        sEntity.setSeasonNumber(season.getSeasonNumber());
        sEntity.setTitle(season.getTitle());
        sEntity.setReleaseDate(season.getReleaseDate());
        sEntity.setPosterUrl(season.getPosterUrl());
        sEntity.setCreatedAt(season.getCreatedAt());
        sEntity.setUpdatedAt(season.getUpdatedAt());
        sEntity.setDeletedAt(season.getDeletedAt());

        Set<EpisodeJpaEntity> episodeEntities = season.getEpisodes().stream()
                .map(ep -> toEpisodeEntity(ep, sEntity, em))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        sEntity.setEpisodes(episodeEntities);

        return sEntity;
    }

    private EpisodeJpaEntity toEpisodeEntity(Episode episode, SeasonJpaEntity seasonEntity, EntityManager em) {
        EpisodeJpaEntity epEntity = new EpisodeJpaEntity();
        epEntity.setId(episode.getId());
        epEntity.setSeason(seasonEntity);
        epEntity.setEpisodeNumber(episode.getEpisodeNumber());
        epEntity.setTitle(episode.getTitle());
        epEntity.setSynopsis(episode.getSynopsis());
        epEntity.setDurationInMinutes(episode.getDuration().minutes());
        epEntity.setReleaseDate(episode.getReleaseDate());
        epEntity.setThumbnailUrl(episode.getThumbnailUrl());
        epEntity.setCreatedAt(episode.getCreatedAt());
        epEntity.setUpdatedAt(episode.getUpdatedAt());
        epEntity.setDeletedAt(episode.getDeletedAt());

        Set<CreditJpaEntity> epCredits = episode.getCredits().stream()
                .map(c -> toCreditEntity(c, null, epEntity, em))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        epEntity.setCredits(epCredits);

        return epEntity;
    }

    private CreditJpaEntity toCreditEntity(Credit credit, TitleJpaEntity title, EpisodeJpaEntity episode, EntityManager em) {
        PersonJpaEntity personRef = em.getReference(PersonJpaEntity.class, credit.personId());
        // Evita SELECT extra ao mapear de volta para o domínio logo após o save()
        PersonJpaEntity personSnapshot = new PersonJpaEntity();
        personSnapshot.setId(credit.personId());
        personSnapshot.setName(credit.personName());

        CreditJpaEntity cEntity = new CreditJpaEntity();
        cEntity.setId(credit.id());
        cEntity.setPerson(personRef);
        cEntity.setTitle(title);
        cEntity.setEpisode(episode);
        cEntity.setRole(credit.role());
        cEntity.setCharacterName(credit.characterName());
        cEntity.setDisplayOrder(credit.displayOrder());
        return cEntity;
    }

    public Title toDomain(TitleJpaEntity entity) {
        Set<Genre> genres = entity.getGenres().stream()
                .map(genreMapper::toDomain)
                .collect(Collectors.toSet());

        List<Credit> titleCredits = entity.getCredits().stream()
                .map(this::toCreditDomain)
                .toList();

        List<Season> seasons = entity.getSeasons().stream()
                .map(this::toSeasonDomain)
                .toList();

        Duration duration = entity.getDurationInMinutes() != null
                ? Duration.ofMinutes(entity.getDurationInMinutes())
                : null;

        return Title.reconstitute(
                entity.getId(),
                entity.getOriginalTitle(),
                entity.getLocalizedTitle(),
                entity.getSynopsis(),
                entity.getType(),
                entity.getStatus(),
                entity.getAgeRating(),
                duration,
                entity.getReleaseDate(),
                entity.getPosterUrl(),
                entity.getBannerUrl(),
                genres,
                seasons,
                titleCredits,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedBy()
        );
    }

    private Season toSeasonDomain(SeasonJpaEntity entity) {
        List<Episode> episodes = entity.getEpisodes().stream()
                .map(this::toEpisodeDomain)
                .toList();

        return Season.reconstitute(
                entity.getId(),
                entity.getSeasonNumber(),
                entity.getTitle(),
                entity.getReleaseDate(),
                entity.getPosterUrl(),
                episodes,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }

    private Episode toEpisodeDomain(EpisodeJpaEntity entity) {
        List<Credit> credits = entity.getCredits().stream()
                .map(this::toCreditDomain)
                .toList();

        return Episode.reconstitute(
                entity.getId(),
                entity.getEpisodeNumber(),
                entity.getTitle(),
                entity.getSynopsis(),
                Duration.ofMinutes(entity.getDurationInMinutes()),
                entity.getReleaseDate(),
                entity.getThumbnailUrl(),
                credits,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }

    private Credit toCreditDomain(CreditJpaEntity entity) {
        return new Credit(
                entity.getId(),
                entity.getPerson().getId(),
                entity.getPerson().getName(),
                entity.getRole(),
                entity.getCharacterName(),
                entity.getDisplayOrder()
        );
    }

}
