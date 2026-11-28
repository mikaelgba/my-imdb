package catalog_service.integration;

import catalog_service.domain.enums.CreditRole;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Episode;
import catalog_service.domain.model.Season;
import catalog_service.domain.vo.Credit;
import catalog_service.domain.vo.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SeasonAndEpisodeControllerTest extends BaseWebTest {

    // --- SEASONS ---

    @Test
    @DisplayName("POST /api/v1/titles/{titleId}/seasons: deve criar temporada e retornar 201 Created")
    void shouldCreateSeason() throws Exception {
        UUID titleId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Season season = Season.create(seasonId, 1, "Arco de Shibuya", LocalDate.of(2023, 8, 31), null);

        when(addSeasonUseCase.execute(any())).thenReturn(season);

        mockMvc.perform(post("/api/v1/titles/{titleId}/seasons", titleId)
                        .with(jwtWithRole("EDITOR"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    { "seasonNumber": 1, "title": "Arco de Shibuya", "releaseDate": "2023-08-31" }
                    """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(seasonId.toString()))
                .andExpect(jsonPath("$.seasonNumber").value(1));
    }

    @Test
    @DisplayName("PUT & DELETE /api/v1/titles/{titleId}/seasons/{seasonId}: deve atualizar (200) e remover (204)")
    void shouldUpdateAndDeleteSeason() throws Exception {
        UUID titleId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Season updated = Season.create(seasonId, 2, "Temporada 2", null, null);

        when(updateSeasonUseCase.execute(any())).thenReturn(updated);

        mockMvc.perform(put("/api/v1/titles/{titleId}/seasons/{seasonId}", titleId, seasonId)
                        .with(jwtWithRole("ADMIN"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    { "seasonNumber": 2, "title": "Temporada 2" }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seasonNumber").value(2));

        mockMvc.perform(delete("/api/v1/titles/{titleId}/seasons/{seasonId}", titleId, seasonId)
                        .with(jwtWithRole("ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/titles/{titleId}/seasons: deve retornar 400 se seasonNumber <= 0")
    void shouldReturn400WhenSeasonNumberIsZero() throws Exception {
        mockMvc.perform(post("/api/v1/titles/{titleId}/seasons", UUID.randomUUID())
                        .with(jwtWithRole("EDITOR"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    { "seasonNumber": 0, "title": "Inválida" }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.seasonNumber").exists());
    }

    // --- EPISODES ---

    @Test
    @DisplayName("POST & GET /episodes: deve cadastrar episódio com diretor próprio e formatar duração")
    void shouldCreateAndGetEpisodeWithCredits() throws Exception {
        UUID titleId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID episodeId = UUID.randomUUID();
        UUID directorId = UUID.randomUUID();

        Credit epDirector = new Credit(UUID.randomUUID(), directorId, "Rian Johnson", CreditRole.DIRECTOR, null, 0);
        Episode ep = Episode.create(
                episodeId, 14, "Ozymandias", "Clímax da série",
                Duration.ofMinutes(48), LocalDate.of(2013, 9, 15), null, List.of(epDirector)
        );

        when(addEpisodeUseCase.execute(any())).thenReturn(ep);
        when(getEpisodeByIdUseCase.execute(titleId, seasonId, episodeId)).thenReturn(ep);

        String body = """
            {
              "episodeNumber": 14,
              "title": "Ozymandias",
              "synopsis": "Clímax da série",
              "durationInMinutes": 48,
              "credits": [
                { "personId": "%s", "role": "DIRECTOR", "displayOrder": 0 }
              ]
            }
            """.formatted(directorId);

        mockMvc.perform(post("/api/v1/titles/{titleId}/seasons/{seasonId}/episodes", titleId, seasonId)
                        .with(jwtWithRole("EDITOR"))
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.formattedDuration").value("48m"))
                .andExpect(jsonPath("$.credits[0].personName").value("Rian Johnson"));

        mockMvc.perform(get("/api/v1/titles/{titleId}/seasons/{seasonId}/episodes/{epId}", titleId, seasonId, episodeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Ozymandias"));
    }

    @Test
    @DisplayName("POST /episodes: deve retornar 400 se duração do episódio for <= 0 ou título vazio")
    void shouldReturn400WhenEpisodeDataIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/titles/{t}/seasons/{s}/episodes", UUID.randomUUID(), UUID.randomUUID())
                        .with(jwtWithRole("ADMIN"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    { "episodeNumber": 1, "title": "", "durationInMinutes": -5 }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.durationInMinutes").exists());
    }

    @Test
    @DisplayName("GET /episodes/{epId}: deve retornar 404 quando episódio não existir")
    void shouldReturn404WhenEpisodeNotFound() throws Exception {
        UUID t = UUID.randomUUID(), s = UUID.randomUUID(), e = UUID.randomUUID();
        when(getEpisodeByIdUseCase.execute(t, s, e))
                .thenThrow(new ResourceNotFoundException("Episódio não encontrado."));

        mockMvc.perform(get("/api/v1/titles/{t}/seasons/{s}/episodes/{e}", t, s, e))
                .andExpect(status().isNotFound());
    }
}
