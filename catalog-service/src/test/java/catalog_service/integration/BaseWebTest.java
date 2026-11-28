package catalog_service.integration;

import catalog_service.application.usecase.episode.*;
import catalog_service.application.usecase.genre.*;
import catalog_service.application.usecase.person.*;
import catalog_service.application.usecase.season.*;
import catalog_service.application.usecase.title.*;
import catalog_service.infrastructure.adapter.in.web.controller.*;
import catalog_service.infrastructure.adapter.in.web.exception.GlobalExceptionHandler;
import catalog_service.infrastructure.config.SecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(controllers = {
        TitleController.class,
        GenreController.class,
        PersonController.class,
        SeasonController.class,
        EpisodeController.class
})
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
public abstract class BaseWebTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean protected JwtDecoder jwtDecoder;

    @MockitoBean protected CreateTitleUseCase createTitleUseCase;
    @MockitoBean protected UpdateTitleUseCase updateTitleUseCase;
    @MockitoBean protected DeleteTitleUseCase deleteTitleUseCase;
    @MockitoBean protected GetTitleByIdUseCase getTitleByIdUseCase;
    @MockitoBean protected ListTitlesUseCase listTitlesUseCase;

    @MockitoBean protected CreateGenreUseCase createGenreUseCase;
    @MockitoBean protected UpdateGenreUseCase updateGenreUseCase;
    @MockitoBean protected ListGenresUseCase listGenresUseCase;
    @MockitoBean protected DeleteGenreUseCase deleteGenreUseCase;

    @MockitoBean protected CreatePersonUseCase createPersonUseCase;
    @MockitoBean protected UpdatePersonUseCase updatePersonUseCase;
    @MockitoBean protected GetPersonByIdUseCase getPersonByIdUseCase;
    @MockitoBean protected ListPeopleUseCase listPeopleUseCase;
    @MockitoBean protected DeletePersonUseCase deletePersonUseCase;

    @MockitoBean protected AddSeasonUseCase addSeasonUseCase;
    @MockitoBean protected UpdateSeasonUseCase updateSeasonUseCase;
    @MockitoBean protected GetSeasonByIdUseCase getSeasonByIdUseCase;
    @MockitoBean protected DeleteSeasonUseCase deleteSeasonUseCase;

    @MockitoBean protected AddEpisodeUseCase addEpisodeUseCase;
    @MockitoBean protected UpdateEpisodeUseCase updateEpisodeUseCase;
    @MockitoBean protected GetEpisodeByIdUseCase getEpisodeByIdUseCase;
    @MockitoBean protected DeleteEpisodeUseCase deleteEpisodeUseCase;

    protected JwtRequestPostProcessor jwtWithRole(String role) {
        return jwt()
                .jwt(b -> b.subject("user-test").claim("roles", List.of(role)))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
