package catalog_service.infrastructure.adapter.out.messaging;

import catalog_service.infrastructure.adapter.out.persistence.entity.OutboxEventJpaEntity;
import catalog_service.infrastructure.adapter.out.persistence.repository.SpringOutboxRepository;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxRelayWorker {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayWorker.class);
    private static final int BATCH_SIZE = 50;

    private final SpringOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String titleEventsTopic;

    public OutboxRelayWorker(SpringOutboxRepository outboxRepository,
                             KafkaTemplate<String, String> kafkaTemplate,
                             @Value("${app.kafka.topics.title-events}") String titleEventsTopic) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.titleEventsTopic = titleEventsTopic;
    }

    @Scheduled(fixedDelayString = "${app.kafka.outbox-poll-ms:1000}")
    @Transactional
    public void relayPendingEvents() {
        // Agora com lock exclusivo por linha no PostgreSQL!
        List<OutboxEventJpaEntity> pending = outboxRepository.lockNextBatch(BATCH_SIZE);

        if (pending.isEmpty()) {
            return;
        }

        for (OutboxEventJpaEntity event : pending) {
            try {
                ProducerRecord<String, String> record = new ProducerRecord<>(
                        titleEventsTopic,
                        event.getAggregateId().toString(),
                        event.getPayload()
                );

                record.headers()
                        .add(new RecordHeader("eventId", event.getId().toString().getBytes(StandardCharsets.UTF_8)))
                        .add(new RecordHeader("eventType", event.getEventType().getBytes(StandardCharsets.UTF_8)))
                        .add(new RecordHeader("aggregateType", event.getAggregateType().getBytes(StandardCharsets.UTF_8)));

                kafkaTemplate.send(record).get(5, TimeUnit.SECONDS);

                event.setProcessedAt(Instant.now());
            } catch (Exception ex) {
                log.error("Erro ao publicar evento Outbox {} no Kafka. Será reprocessado no próximo ciclo.", event.getId(), ex);
                break;
            }
        }

        outboxRepository.saveAll(pending);
    }

    @Scheduled(cron = "${app.kafka.outbox-cleanup-cron:0 0 3 * * *}")
    @Transactional
    public void purgeOldProcessedEvents() {
        Instant threshold = Instant.now().minus(java.time.Duration.ofDays(7));
        int deleted = outboxRepository.deleteProcessedBefore(threshold);
        if (deleted > 0) {
            log.info("Outbox housekeeping: {} eventos processados antigos removidos.", deleted);
        }
    }
}
