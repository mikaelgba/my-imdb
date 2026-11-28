package catalog_service.infrastructure.adapter.out.id;

import catalog_service.application.port.IdGeneratorPort;
import com.github.f4b6a3.uuid.UuidCreator;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class UuidV7GeneratorAdapter implements IdGeneratorPort {

    @Override
    public UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }
}
