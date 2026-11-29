package catalog_service.infrastructure.adapter.out.persistence.repository;

import catalog_service.infrastructure.adapter.out.persistence.entity.OutboxEventJpaEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SpringOutboxRepository extends JpaRepository<OutboxEventJpaEntity, UUID> {

    @Query(value = """
        SELECT * FROM outbox_events
        WHERE processed_at IS NULL
        ORDER BY created_at ASC
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxEventJpaEntity> lockNextBatch(@Param("batchSize") int batchSize);

    List<OutboxEventJpaEntity> findByProcessedAtIsNullOrderByCreatedAtAsc(Pageable pageable);

    @Modifying
    @Query("DELETE FROM OutboxEventJpaEntity e WHERE e.processedAt IS NOT NULL AND e.processedAt < :threshold")
    int deleteProcessedBefore(@Param("threshold") Instant threshold);
}
