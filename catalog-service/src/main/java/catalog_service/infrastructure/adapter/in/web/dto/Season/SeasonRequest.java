package catalog_service.infrastructure.adapter.in.web.dto.Season;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record SeasonRequest(
        @Positive(message = "O número da temporada deve ser maior que zero.")
        int seasonNumber,

        @Size(max = 255)
        String title,

        LocalDate releaseDate,

        @Size(max = 500)
        String posterUrl
) {}

