package catalog_service.infrastructure.adapter.out.persistence.adapter;

import catalog_service.application.port.OutboxPort;
import catalog_service.domain.event.TitleDomainEvent;
import catalog_service.infrastructure.adapter.out.persistence.entity.OutboxEventJpaEntity;
import catalog_service.infrastructure.adapter.out.persistence.repository.SpringOutboxRepository;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.util.List;

@Component
public class OutboxPersistenceAdapter implements OutboxPort {

    private final SpringOutboxRepository repository;
    private final ObjectMapper objectMapper;

    public OutboxPersistenceAdapter(SpringOutboxRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void saveEvents(List<TitleDomainEvent> events) {
        if (events == null || events.isEmpty()) return;

        List<OutboxEventJpaEntity> entities = events.stream()
                .map(event -> {
                    OutboxEventJpaEntity entity = new OutboxEventJpaEntity();
                    entity.setId(event.eventId());
                    entity.setAggregateType("TITLE");
                    entity.setAggregateId(event.titleId());
                    entity.setEventType(event.eventType());
                    entity.setPayload(objectMapper.writeValueAsString(event));
                    entity.setCreatedAt(event.occurredAt());
                    return entity;
                })
                .toList();

        repository.saveAll(entities);
    }
}
