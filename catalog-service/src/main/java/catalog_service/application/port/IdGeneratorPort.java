package catalog_service.application.port;

import java.util.UUID;

public interface IdGeneratorPort {
    UUID generate(); // Implementado na infra usando UUIDv7
}
