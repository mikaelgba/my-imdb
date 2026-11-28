package catalog_service.infrastructure.adapter.in.web.dto.Credit;

import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.domain.enums.CreditRole;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CreditRequest(
        @NotNull(message = "O ID da pessoa é obrigatório.")
        UUID personId,

        @NotNull(message = "O papel (role) é obrigatório.")
        CreditRole role,

        @Size(max = 150, message = "O nome do personagem deve ter no máximo 150 caracteres.")
        String characterName,

        @Min(value = 0, message = "A ordem de exibição não pode ser negativa.")
        int displayOrder
) {
    public CreditResolver.CreditInput toInput() {
        return new CreditResolver.CreditInput(personId, role, characterName, displayOrder);
    }
}
