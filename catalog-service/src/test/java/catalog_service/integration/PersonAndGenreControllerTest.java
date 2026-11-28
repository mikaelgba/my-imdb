package catalog_service.integration;

import catalog_service.domain.exception.DomainException;
import catalog_service.domain.model.Person;
import catalog_service.domain.pagination.PageResult;
import catalog_service.domain.vo.Genre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PersonAndGenreControllerTest extends BaseWebTest {

    // --- PEOPLE ---

    @Test
    @DisplayName("POST & GET /api/v1/people: deve cadastrar e listar pessoas paginadas")
    void shouldCreateAndListPeople() throws Exception {
        UUID id = UUID.randomUUID();
        Person person = Person.create(id, "Hayao Miyazaki", "Cofundador Studio Ghibli", LocalDate.of(1941, 1, 5), null);

        when(createPersonUseCase.execute(any())).thenReturn(person);
        when(listPeopleUseCase.execute(eq("miyazaki"), any()))
                .thenReturn(new PageResult<>(List.of(person), 0, 20, 1, 1));

        mockMvc.perform(post("/api/v1/people")
                        .with(jwtWithRole("EDITOR"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    {
                      "name": "Hayao Miyazaki",
                      "bio": "Cofundador Studio Ghibli",
                      "birthDate": "1941-01-05"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Hayao Miyazaki"));

        mockMvc.perform(get("/api/v1/people").param("name", "miyazaki"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(id.toString()));
    }

    @Test
    @DisplayName("POST /api/v1/people: deve retornar 400 se data de nascimento for futura (@PastOrPresent)")
    void shouldReturn400WhenBirthDateIsInFuture() throws Exception {
        String futureDate = LocalDate.now().plusDays(10).toString();

        mockMvc.perform(post("/api/v1/people")
                        .with(jwtWithRole("ADMIN"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    { "name": "Viajante do Tempo", "birthDate": "%s" }
                    """.formatted(futureDate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.birthDate").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/people/{id}: deve retornar 422 se pessoa estiver vinculada a créditos")
    void shouldReturn422WhenDeletingCreditedPerson() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new DomainException("Não é possível excluir uma pessoa vinculada a elencos."))
                .when(deletePersonUseCase).execute(id);

        mockMvc.perform(delete("/api/v1/people/{id}", id)
                        .with(jwtWithRole("ADMIN")))
                .andExpect(status().isUnprocessableEntity());
    }

    // --- GENRES ---

    @Test
    @DisplayName("PUT & GET & DELETE /api/v1/genres: deve atualizar, listar e excluir gênero")
    void shouldUpdateListAndDeleteGenre() throws Exception {
        UUID id = UUID.randomUUID();
        Genre doc = new Genre(id, "Documentário", "documentario");

        when(updateGenreUseCase.execute(id, "Documentário")).thenReturn(doc);
        when(listGenresUseCase.execute()).thenReturn(List.of(doc));

        mockMvc.perform(put("/api/v1/genres/{id}", id)
                        .with(jwtWithRole("EDITOR"))
                        .contentType(APPLICATION_JSON)
                        .content("""
                    { "name": "Documentário" }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("documentario"));

        mockMvc.perform(get("/api/v1/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Documentário"));

        mockMvc.perform(delete("/api/v1/genres/{id}", id)
                        .with(jwtWithRole("ADMIN")))
                .andExpect(status().isNoContent());
    }
}
