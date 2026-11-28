package catalog_service.application.port;

import java.util.Optional;

public interface AuthenticatedUserPort {
    Optional<String> currentUserId();
}