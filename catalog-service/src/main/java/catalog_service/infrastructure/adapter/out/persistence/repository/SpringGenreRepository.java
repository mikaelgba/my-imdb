package catalog_service.infrastructure.adapter.out.persistence.repository;

import catalog_service.infrastructure.adapter.out.persistence.entity.GenreJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.UUID;

public interface SpringGenreRepository extends JpaRepository<GenreJpaEntity, UUID> {

    boolean existsBySlug(String slug);

    @Query("SELECT COUNT(t) > 0 FROM TitleJpaEntity t JOIN t.genres g WHERE g.id = :genreId")
    boolean isUsedInTitles(UUID genreId);
}
