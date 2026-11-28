package catalog_service.infrastructure.adapter.in.web.dto.genre;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequest(
        @NotBlank(message = "O nome do gênero é obrigatório.")
        @Size(max = 80, message = "O nome do gênero deve ter no máximo 80 caracteres.")
        String name
) {}
