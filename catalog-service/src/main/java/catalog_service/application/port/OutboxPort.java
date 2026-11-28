package catalog_service.application.port;

import catalog_service.domain.event.TitleDomainEvent;
import java.util.List;

public interface OutboxPort {

    void saveEvents(List<TitleDomainEvent> events);
}
