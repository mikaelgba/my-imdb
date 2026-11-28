package catalog_service.infrastructure.adapter.in.web.dto.Episode;

import catalog_service.infrastructure.adapter.in.web.dto.Credit.CreditRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public record EpisodeRequest(
        @Positive(message = "O número do episódio deve ser maior que zero.")
        int episodeNumber,

        @NotBlank(message = "O título do episódio é obrigatório.")
        @Size(max = 255)
        String title,

        String synopsis,

        @Positive(message = "A duração do episódio deve ser maior que zero.")
        int durationInMinutes,

        LocalDate releaseDate,

        @Size(max = 500)
        String thumbnailUrl,

        @Valid
        List<CreditRequest> credits
) {}
