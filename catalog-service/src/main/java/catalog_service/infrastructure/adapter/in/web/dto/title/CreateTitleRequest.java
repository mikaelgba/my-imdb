package catalog_service.infrastructure.adapter.in.web.dto.title;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.infrastructure.adapter.in.web.dto.Credit.CreditRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record CreateTitleRequest(
        @NotBlank(message = "O título original é obrigatório.")
        @Size(max = 255)
        String originalTitle,

        @Size(max = 255)
        String localizedTitle,

        String synopsis,

        @NotNull(message = "O tipo de mídia é obrigatório (MOVIE, SERIES, ANIME).")
        MediaType type,

        @NotNull(message = "O status é obrigatório.")
        MediaStatus status,

        @NotNull(message = "A classificação indicativa é obrigatória.")
        AgeRating ageRating,

        @Positive(message = "A duração deve ser maior que zero.")
        Integer durationInMinutes,

        LocalDate releaseDate,

        @Size(max = 500)
        String posterUrl,

        @Size(max = 500)
        String bannerUrl,

        @NotEmpty(message = "Informe ao menos um gênero.")
        Set<UUID> genreIds,

        @Valid
        List<CreditRequest> credits
) {}
