package catalog_service.infrastructure.adapter.out.persistence.repository;

import catalog_service.infrastructure.adapter.out.persistence.entity.TitleJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;
import java.util.UUID;

public interface SpringTitleRepository extends JpaRepository<TitleJpaEntity, UUID>,
        JpaSpecificationExecutor<TitleJpaEntity> {

    @EntityGraph(attributePaths = {"genres", "seasons", "credits", "credits.person"})
    Optional<TitleJpaEntity> findByIdAndDeletedAtIsNull(UUID id);
}
