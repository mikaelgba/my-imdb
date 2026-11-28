package catalog_service.infrastructure.adapter.in.web.controller;

import catalog_service.application.usecase.season.AddSeasonUseCase;
import catalog_service.application.usecase.season.DeleteSeasonUseCase;
import catalog_service.application.usecase.season.GetSeasonByIdUseCase;
import catalog_service.application.usecase.season.UpdateSeasonUseCase;
import catalog_service.domain.model.Season;
import catalog_service.infrastructure.adapter.in.web.dto.Season.SeasonRequest;
import catalog_service.infrastructure.adapter.in.web.dto.Season.SeasonResponse;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/titles/{titleId}/seasons")
@Tag(name = "Temporadas", description = "Gerenciamento de temporadas de séries e animes")
public class SeasonController {

    private final AddSeasonUseCase addSeasonUseCase;
    private final UpdateSeasonUseCase updateSeasonUseCase;
    private final GetSeasonByIdUseCase getSeasonByIdUseCase;
    private final DeleteSeasonUseCase deleteSeasonUseCase;

    public SeasonController(AddSeasonUseCase addSeasonUseCase,
                            UpdateSeasonUseCase updateSeasonUseCase,
                            GetSeasonByIdUseCase getSeasonByIdUseCase,
                            DeleteSeasonUseCase deleteSeasonUseCase) {
        this.addSeasonUseCase = addSeasonUseCase;
        this.updateSeasonUseCase = updateSeasonUseCase;
        this.getSeasonByIdUseCase = getSeasonByIdUseCase;
        this.deleteSeasonUseCase = deleteSeasonUseCase;
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Adicionar temporada", description = "Adiciona uma temporada a uma série ou anime e invalida o cache do título. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Temporada criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado (requer ADMIN ou EDITOR)", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Regra violada (ex: título é MOVIE ou temporada duplicada)", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<SeasonResponse> create(@PathVariable UUID titleId,
                                                 @Valid @RequestBody SeasonRequest request) {
        var command = new AddSeasonUseCase.Command(
                titleId, request.seasonNumber(), request.title(), request.releaseDate(), request.posterUrl()
        );
        Season created = addSeasonUseCase.execute(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{seasonId}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(SeasonResponse.from(created));
    }

    @PutMapping("/{seasonId}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Atualizar temporada", description = "Atualiza dados de uma temporada existente. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Temporada atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título ou temporada não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Conflito de número de temporada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<SeasonResponse> update(@PathVariable UUID titleId,
                                                 @PathVariable UUID seasonId,
                                                 @Valid @RequestBody SeasonRequest request) {
        var command = new UpdateSeasonUseCase.Command(
                titleId, seasonId, request.seasonNumber(), request.title(), request.releaseDate(), request.posterUrl()
        );
        Season updated = updateSeasonUseCase.execute(command);
        return ResponseEntity.ok(SeasonResponse.from(updated));
    }

    @GetMapping("/{seasonId}")
    @Operation(summary = "Buscar temporada por ID", description = "Retorna os detalhes da temporada e seus episódios ativos. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Temporada encontrada"),
            @ApiResponse(responseCode = "404", description = "Título ou temporada não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<SeasonResponse> getById(@PathVariable UUID titleId, @PathVariable UUID seasonId) {
        return ResponseEntity.ok(SeasonResponse.from(getSeasonByIdUseCase.execute(titleId, seasonId)));
    }

    @DeleteMapping("/{seasonId}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Remover temporada (Soft Delete)", description = "Exclui logicamente a temporada e seus episódios. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Temporada removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título ou temporada não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID titleId, @PathVariable UUID seasonId) {
        deleteSeasonUseCase.execute(titleId, seasonId);
        return ResponseEntity.noContent().build();
    }
}
