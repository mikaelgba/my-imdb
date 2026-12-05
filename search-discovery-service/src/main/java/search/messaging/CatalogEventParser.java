package search.messaging;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.stereotype.Component;
import search.dto.event.*;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class CatalogEventParser {

    private static final String EVENT_TYPE_HEADER = "eventType";

    private final JsonMapper jsonMapper;

    public CatalogTitleEvent parse(ConsumerRecord<String, String> record) {
        String rawEventType = extractHeader(record, EVENT_TYPE_HEADER);

        CatalogEventType eventType = CatalogEventType.fromHeader(rawEventType)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Header 'eventType' ausente ou desconhecido: " + rawEventType
                ));

        String payload = record.value();
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("Payload JSON vazio para o evento: " + eventType);
        }

        return switch (eventType) {
            case TITLE_CREATED -> jsonMapper.readValue(payload, TitleCreatedEvent.class);
            case TITLE_UPDATED -> jsonMapper.readValue(payload, TitleUpdatedEvent.class);
            case TITLE_DELETED -> jsonMapper.readValue(payload, TitleDeletedEvent.class);
        };
    }

    private String extractHeader(ConsumerRecord<String, String> record, String headerName) {
        Header header = record.headers().lastHeader(headerName);
        if (header == null || header.value() == null) {
            return null;
        }
        return new String(header.value(), StandardCharsets.UTF_8);
    }
}
