package search.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverRecord;
import reactor.util.retry.Retry;
import search.dto.event.CatalogTitleEvent;
import search.service.CatalogSyncService;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogEventConsumer implements SmartLifecycle {

    private static final String UNKNOWN_KEY = "unknown-key";

    private final KafkaReceiver<String, String> catalogKafkaReceiver;
    private final CatalogEventParser eventParser;
    private final CatalogSyncService catalogSyncService;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private Disposable subscription;

    @Override
    public void start() {
        if (running.compareAndSet(false, true)) {
            log.info("Iniciando consumidor reativo do Kafka para eventos do catálogo...");
            this.subscription = catalogKafkaReceiver.receive()
                    .groupBy(record -> record.key() != null ? record.key() : UNKNOWN_KEY)
                    .flatMap(group -> group.concatMap(this::handleRecord))
                    .onErrorContinue((throwable, obj) ->
                            log.error("Erro inesperado no stream principal do Kafka (mantendo consumer ativo): {}",
                                    throwable.getMessage(), throwable))
                    .subscribe();
        }
    }

    private Mono<Void> handleRecord(ReceiverRecord<String, String> record) {
        CatalogTitleEvent event;
        try {
            event = eventParser.parse(record);
        } catch (Exception ex) {
            // Poison Pill: erro de parsing/contrato não se resolve com retry; loga e confirma offset
            log.error("Mensagem inválida (Poison Pill) descartada no tópico={}, partição={}, offset={}, key={}: {}",
                    record.topic(), record.partition(), record.offset(), record.key(), ex.getMessage());
            record.receiverOffset().acknowledge();
            return Mono.empty();
        }

        return catalogSyncService.processEvent(event)
                .retryWhen(Retry.backoff(3, Duration.ofMillis(500))
                        .doBeforeRetry(signal -> log.warn(
                                "Tentativa {}/3 falhou ao processar eventId={} (key={}). Retentando...",
                                signal.totalRetries() + 1, event.eventId(), record.key())))
                .doOnSuccess(unused -> record.receiverOffset().acknowledge())
                .doOnError(ex -> log.error(
                        "Falha definitiva após retries ao processar eventId={} (tópico={}, partição={}, offset={}): {}",
                        event.eventId(), record.topic(), record.partition(), record.offset(), ex.getMessage(), ex))
                .onErrorResume(ex -> Mono.empty());
    }

    @Override
    public void stop() {
        if (running.compareAndSet(true, false)) {
            log.info("Encerrando consumidor reativo do Kafka...");
            if (subscription != null && !subscription.isDisposed()) {
                subscription.dispose();
            }
        }
    }

    @Override
    public boolean isRunning() {
        return running.get();
    }
}
