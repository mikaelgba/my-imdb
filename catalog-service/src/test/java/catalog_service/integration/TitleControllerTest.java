package catalog_service.integration;

import catalog_service.domain.enums.AgeRating;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.exception.ResourceNotFoundException;
import catalog_service.domain.model.Title;
import catalog_service.domain.pagination.PageResult;
import catalog_service.domain.vo.Duration;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TitleControllerTest extends BaseWebTest {

    @Test
    @DisplayName("GET /api/v1/titles/{id}: deve retornar 200 OK com detalhes completos e auditoria do título")
    void shouldGetTitleById() throws Exception {
        UUID id = UUID.randomUUID();
        Genre doc = new Genre(UUID.randomUUID(), "Documentário", "documentario");
        Title title = Title.create(
                id, "Planet Earth", "Planeta Terra", "Natureza",
                MediaType.SERIES, MediaStatus.FINISHED, AgeRating.L,
                null, LocalDate.of(2006, 3, 5), null, null,
                Set.of(doc), List.of(), "user-creator-01", UUID::randomUUID
        );

        when(getTitleByIdUseCase.execute(id)).thenReturn(title);

        mockMvc.perform(get("/api/v1/titles/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.localizedTitle").value("Planeta Terra"))
                .andExpect(jsonPath("$.genres[0].slug").value("documentario"))
                .andExpect(jsonPath("$.createdBy").value("user-creator-01"))
                .andExpect(jsonPath("$.updatedBy").value("user-creator-01"));
    }

    @Test
    @DisplayName("GET /api/v1/titles: deve repassar filtros de query params e retornar página")
    void shouldListTitlesWithFilters() throws Exception {
        Genre action = new Genre(UUID.randomUUID(), "Ação", "acao");
        Title anime = Title.create(
                UUID.randomUUID(), "Demon Slayer", "Kimetsu no Yaiba", null,
                MediaType.ANIME, MediaStatus.ONGOING, AgeRating.AGE_16,
                null, null, null, null, Set.of(action), List.of(), "user-creator-01", UUID::randomUUID
        );

        when(listTitlesUseCase.execute(eq(MediaType.ANIME), eq(MediaStatus.ONGOING), eq("acao"), eq("demon"), any()))
                .thenReturn(new PageResult<>(List.of(anime), 0, 10, 1, 1));

        mockMvc.perform(get("/api/v1/titles")
                        .param("type", "ANIME")
                        .param("status", "ONGOING")
                        .param("genre", "acao")
                        .param("search", "demon")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].originalTitle").value("Demon Slayer"));
    }

    @Test
    @DisplayName("PUT /api/v1/titles/{id}: deve atualizar título com role EDITOR e retornar 200 OK com updatedBy atualizado")
    void shouldUpdateTitleWithEditorRole() throws Exception {
        UUID id = UUID.randomUUID();
        UUID genreId = UUID.randomUUID();
        Genre drama = new Genre(genreId, "Drama", "drama");

        Title updated = Title.create(
                id, "Oppenheimer", "Oppenheimer", "Sinopse",
                MediaType.MOVIE, MediaStatus.FINISHED, AgeRating.AGE_16,
                Duration.ofMinutes(180), null, null, null, Set.of(drama), List.of(), "user-creator-01", UUID::randomUUID
        );
        updated.update(
                "Oppenheimer", "Oppenheimer (Atualizado)", "Sinopse",
                MediaStatus.FINISHED, AgeRating.AGE_16, Duration.ofMinutes(180),
                null, null, null, Set.of(drama), List.of(), "user-editor-02", UUID::randomUUID
        );

        when(updateTitleUseCase.execute(any())).thenReturn(updated);

        String body = """
            {
              "originalTitle": "Oppenheimer",
              "localizedTitle": "Oppenheimer (Atualizado)",
              "status": "FINISHED",
              "ageRating": "AGE_16",
              "durationInMinutes": 180,
              "genreIds": ["%s"]
            }
            """.formatted(genreId);

        mockMvc.perform(put("/api/v1/titles/{id}", id)
                        .with(jwtWithRole("EDITOR"))
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.localizedTitle").value("Oppenheimer (Atualizado)"))
                .andExpect(jsonPath("$.createdBy").value("user-creator-01"))
                .andExpect(jsonPath("$.updatedBy").value("user-editor-02"));
    }

    @Test
    @DisplayName("GET /api/v1/titles/{id}: deve retornar 400 Bad Request se UUID na URL for malformado")
    void shouldReturn400WhenPathUuidIsMalformed() throws Exception {
        mockMvc.perform(get("/api/v1/titles/nao-e-um-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição malformada"));
    }

    @Test
    @DisplayName("POST /api/v1/titles: deve retornar 409 Conflict quando houver violação de integridade no banco")
    void shouldReturn409OnDataIntegrityViolation() throws Exception {
        when(createTitleUseCase.execute(any()))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        String body = """
            {
              "originalTitle": "Filme Duplicado",
              "type": "MOVIE",
              "status": "FINISHED",
              "ageRating": "L",
              "durationInMinutes": 90,
              "genreIds": ["%s"]
            }
            """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/titles")
                        .with(jwtWithRole("ADMIN"))
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de dados"));
    }

    @Test
    @DisplayName("DELETE /api/v1/titles/{id}: deve retornar 404 se título não existir")
    void shouldReturn404WhenDeletingMissingTitle() throws Exception {
        UUID missingId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Título não encontrado."))
                .when(deleteTitleUseCase).execute(missingId);

        mockMvc.perform(delete("/api/v1/titles/{id}", missingId)
                        .with(jwtWithRole("ADMIN")))
                .andExpect(status().isNotFound());
    }
}