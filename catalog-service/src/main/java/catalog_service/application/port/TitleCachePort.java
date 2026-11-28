package catalog_service.application.port;

import catalog_service.domain.model.Title;
import java.util.Optional;
import java.util.UUID;

public interface TitleCachePort {

    Optional<Title> get(UUID titleId);

    void put(Title title);

    void evict(UUID titleId);
}
