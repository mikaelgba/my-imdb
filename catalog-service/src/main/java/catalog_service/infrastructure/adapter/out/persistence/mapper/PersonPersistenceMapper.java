package catalog_service.infrastructure.adapter.out.persistence.mapper;

import catalog_service.domain.model.Person;
import catalog_service.infrastructure.adapter.out.persistence.entity.PersonJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ObjectFactory;

@Mapper
public interface PersonPersistenceMapper {

    PersonJpaEntity toEntity(Person domain);

    Person toDomain(PersonJpaEntity entity);

    @ObjectFactory
    default Person reconstitutePerson(PersonJpaEntity entity) {
        return Person.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getBio(),
                entity.getBirthDate(),
                entity.getPhotoUrl(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
