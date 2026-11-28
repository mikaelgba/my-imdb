package catalog_service.infrastructure.adapter.out.persistence.mapper;

import catalog_service.domain.vo.Genre;
import catalog_service.infrastructure.adapter.out.persistence.entity.GenreJpaEntity;
import org.mapstruct.Mapper;

@Mapper
public interface GenrePersistenceMapper {
    GenreJpaEntity toEntity(Genre domain);
    Genre toDomain(GenreJpaEntity entity);
}
