package catalog_service.infrastructure.adapter.in.web.controller;

import catalog_service.application.usecase.episode.AddEpisodeUseCase;
import catalog_service.application.usecase.episode.DeleteEpisodeUseCase;
import catalog_service.application.usecase.episode.GetEpisodeByIdUseCase;
import catalog_service.application.usecase.episode.UpdateEpisodeUseCase;
import catalog_service.application.usecase.shared.CreditResolver.*;
import catalog_service.domain.model.Episode;
import catalog_service.infrastructure.adapter.in.web.dto.Episode.EpisodeRequest;
import catalog_service.infrastructure.adapter.in.web.dto.Episode.EpisodeResponse;
import catalog_service.infrastructure.adapter.in.web.dto.Credit.*;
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
@RequestMapping("/api/v1/titles/{titleId}/seasons/{seasonId}/episodes")
@Tag(name = "Episódios", description = "Gerenciamento de episódios com duração e elenco/equipe técnica específicos")
public class EpisodeController {

    private final AddEpisodeUseCase addEpisodeUseCase;
    private final UpdateEpisodeUseCase updateEpisodeUseCase;
    private final GetEpisodeByIdUseCase getEpisodeByIdUseCase;
    private final DeleteEpisodeUseCase deleteEpisodeUseCase;

    public EpisodeController(AddEpisodeUseCase addEpisodeUseCase,
                             UpdateEpisodeUseCase updateEpisodeUseCase,
                             GetEpisodeByIdUseCase getEpisodeByIdUseCase,
                             DeleteEpisodeUseCase deleteEpisodeUseCase) {
        this.addEpisodeUseCase = addEpisodeUseCase;
        this.updateEpisodeUseCase = updateEpisodeUseCase;
        this.getEpisodeByIdUseCase = getEpisodeByIdUseCase;
        this.deleteEpisodeUseCase = deleteEpisodeUseCase;
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Adicionar episódio", description = "Cadastra um episódio com duração e elenco/equipe técnica específicos. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Episódio criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título, temporada ou pessoa dos créditos não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Número de episódio duplicado na temporada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EpisodeResponse> create(@PathVariable UUID titleId,
                                                  @PathVariable UUID seasonId,
                                                  @Valid @RequestBody EpisodeRequest request) {
        var command = new AddEpisodeUseCase.Command(
                titleId,
                seasonId,
                request.episodeNumber(),
                request.title(),
                request.synopsis(),
                request.durationInMinutes(),
                request.releaseDate(),
                request.thumbnailUrl(),
                toCreditInputs(request.credits())
        );

        Episode created = addEpisodeUseCase.execute(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{episodeId}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(EpisodeResponse.from(created));
    }

    @PutMapping("/{episodeId}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Atualizar episódio", description = "Atualiza dados e créditos do episódio e invalida o cache do título. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Episódio atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título, temporada, episódio ou pessoa não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Regra de negócio violada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EpisodeResponse> update(@PathVariable UUID titleId,
                                                  @PathVariable UUID seasonId,
                                                  @PathVariable UUID episodeId,
                                                  @Valid @RequestBody EpisodeRequest request) {
        var command = new UpdateEpisodeUseCase.Command(
                titleId,
                seasonId,
                episodeId,
                request.episodeNumber(),
                request.title(),
                request.synopsis(),
                request.durationInMinutes(),
                request.releaseDate(),
                request.thumbnailUrl(),
                toCreditInputs(request.credits())
        );

        Episode updated = updateEpisodeUseCase.execute(command);
        return ResponseEntity.ok(EpisodeResponse.from(updated));
    }

    @GetMapping("/{episodeId}")
    @Operation(summary = "Buscar episódio por ID", description = "Retorna detalhes e créditos específicos do episódio. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Episódio encontrado"),
            @ApiResponse(responseCode = "404", description = "Título, temporada ou episódio não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<EpisodeResponse> getById(@PathVariable UUID titleId,
                                                   @PathVariable UUID seasonId,
                                                   @PathVariable UUID episodeId) {
        return ResponseEntity.ok(EpisodeResponse.from(getEpisodeByIdUseCase.execute(titleId, seasonId, episodeId)));
    }

    @DeleteMapping("/{episodeId}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Remover episódio (Soft Delete)", description = "Exclui logicamente o episódio e recalcula a duração da temporada. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Episódio removido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título, temporada ou episódio não encontrado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID titleId,
                                       @PathVariable UUID seasonId,
                                       @PathVariable UUID episodeId) {
        deleteEpisodeUseCase.execute(titleId, seasonId, episodeId);
        return ResponseEntity.noContent().build();
    }

    private List<CreditInput> toCreditInputs(List<CreditRequest> requests) {
        if (requests == null) return List.of();
        return requests.stream()
                .map(c -> new CreditInput(c.personId(), c.role(), c.characterName(), c.displayOrder()))
                .toList();
    }
}