package catalog_service.infrastructure.adapter.out.persistence.repository;

import catalog_service.infrastructure.adapter.out.persistence.entity.PersonJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.UUID;

public interface SpringPersonRepository extends JpaRepository<PersonJpaEntity, UUID> {

    Page<PersonJpaEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT COUNT(c) > 0 FROM CreditJpaEntity c WHERE c.person.id = :personId")
    boolean isReferencedInCredits(UUID personId);
}
