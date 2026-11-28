package catalog_service.infrastructure.adapter.in.web.dto.person;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PersonRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String name,

        String bio,

        @PastOrPresent(message = "A data de nascimento não pode ser futura.")
        LocalDate birthDate,

        @Size(max = 500, message = "A URL da foto deve ter no máximo 500 caracteres.")
        String photoUrl
) {}

