package catalog_service.infrastructure.adapter.in.web.controller;

import catalog_service.application.usecase.genre.CreateGenreUseCase;
import catalog_service.application.usecase.genre.DeleteGenreUseCase;
import catalog_service.application.usecase.genre.ListGenresUseCase;
import catalog_service.application.usecase.genre.UpdateGenreUseCase;
import catalog_service.domain.vo.Genre;
import catalog_service.infrastructure.adapter.in.web.dto.genre.GenreRequest;
import catalog_service.infrastructure.adapter.in.web.dto.genre.GenreResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/genres")
@Tag(name = "Gêneros", description = "Gerenciamento de gêneros do catálogo (ex: Ação, Documentário, Sci-Fi)")
public class GenreController {

    private final CreateGenreUseCase createGenreUseCase;
    private final UpdateGenreUseCase updateGenreUseCase;
    private final ListGenresUseCase listGenresUseCase;
    private final DeleteGenreUseCase deleteGenreUseCase;

    public GenreController(CreateGenreUseCase createGenreUseCase,
                           UpdateGenreUseCase updateGenreUseCase,
                           ListGenresUseCase listGenresUseCase,
                           DeleteGenreUseCase deleteGenreUseCase) {
        this.createGenreUseCase = createGenreUseCase;
        this.updateGenreUseCase = updateGenreUseCase;
        this.listGenresUseCase = listGenresUseCase;
        this.deleteGenreUseCase = deleteGenreUseCase;
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Cadastrar gênero", description = "Cria um novo gênero e gera seu slug normalizado automaticamente. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Gênero criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Nome inválido", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Já existe um gênero com o mesmo slug", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<GenreResponse> create(@Valid @RequestBody GenreRequest request) {
        Genre created = createGenreUseCase.execute(request.name());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(GenreResponse.from(created));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Atualizar gênero", description = "Atualiza nome e slug de um gênero existente. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Gênero atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Gênero não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Slug duplicado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<GenreResponse> update(@PathVariable UUID id, @Valid @RequestBody GenreRequest request) {
        Genre updated = updateGenreUseCase.execute(id, request.name());
        return ResponseEntity.ok(GenreResponse.from(updated));
    }

    @GetMapping
    @Operation(summary = "Listar gêneros", description = "Retorna todos os gêneros ordenados por nome. Endpoint público.")
    @ApiResponse(responseCode = "200", description = "Lista de gêneros retornada com sucesso")
    public ResponseEntity<List<GenreResponse>> listAll() {
        List<GenreResponse> response = listGenresUseCase.execute().stream()
                .map(GenreResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Remover gênero", description = "Exclui gênero que não esteja associado a títulos. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Gênero removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Gênero não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Gênero vinculado a títulos existentes", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteGenreUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
