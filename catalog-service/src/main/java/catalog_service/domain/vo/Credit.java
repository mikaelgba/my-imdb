package catalog_service.domain.vo;

import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.exception.DomainException;
import java.util.UUID;

public record Credit(
        UUID id,
        UUID personId,
        String personName,
        CreditRole role,
        String characterName,
        int displayOrder
) {
    public Credit {
        if (id == null) throw new DomainException("ID do crédito é obrigatório.");
        if (personId == null) throw new DomainException("ID da pessoa é obrigatório.");
        if (role == null) throw new DomainException("Papel (role) é obrigatório.");
        if (displayOrder < 0) throw new DomainException("Ordem de exibição não pode ser negativa.");

        if (role.requiresCharacterName() && (characterName == null || characterName.isBlank())) {
            throw new DomainException("O papel " + role + " exige o nome do personagem.");
        }
        if (!role.requiresCharacterName() && characterName != null && !characterName.isBlank()) {
            throw new DomainException("O papel " + role + " não deve possuir nome de personagem.");
        }
    }
}
