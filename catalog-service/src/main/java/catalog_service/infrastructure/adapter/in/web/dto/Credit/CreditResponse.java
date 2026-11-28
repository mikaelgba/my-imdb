package catalog_service.infrastructure.adapter.in.web.dto.Credit;

import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.vo.Credit;
import java.util.UUID;

public record CreditResponse(
        UUID id,
        UUID personId,
        String personName,
        CreditRole role,
        String characterName,
        int displayOrder
) {
    public static CreditResponse from(Credit c) {
        return new CreditResponse(
                c.id(),
                c.personId(),
                c.personName(),
                c.role(),
                c.characterName(),
                c.displayOrder()
        );
    }
}
