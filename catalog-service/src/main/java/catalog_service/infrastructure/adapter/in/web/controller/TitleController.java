package catalog_service.infrastructure.adapter.in.web.controller;

import catalog_service.application.usecase.shared.CreditResolver;
import catalog_service.application.usecase.title.*;
import catalog_service.domain.enums.MediaStatus;
import catalog_service.domain.enums.MediaType;
import catalog_service.domain.model.Title;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;
import catalog_service.infrastructure.adapter.in.web.dto.Credit.CreditRequest;
import catalog_service.infrastructure.adapter.in.web.dto.title.CreateTitleRequest;
import catalog_service.infrastructure.adapter.in.web.dto.title.TitleDetailResponse;
import catalog_service.infrastructure.adapter.in.web.dto.title.TitleSummaryResponse;
import catalog_service.infrastructure.adapter.in.web.dto.title.UpdateTitleRequest;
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
@RequestMapping("/api/v1/titles")
@Tag(name = "Títulos (Filmes, Séries e Animes)", description = "Catálogo principal com publicação automática de eventos no Kafka")
public class TitleController {

    private final CreateTitleUseCase createTitleUseCase;
    private final UpdateTitleUseCase updateTitleUseCase;
    private final DeleteTitleUseCase deleteTitleUseCase;
    private final GetTitleByIdUseCase getTitleByIdUseCase;
    private final ListTitlesUseCase listTitlesUseCase;

    public TitleController(CreateTitleUseCase createTitleUseCase,
                           UpdateTitleUseCase updateTitleUseCase,
                           DeleteTitleUseCase deleteTitleUseCase,
                           GetTitleByIdUseCase getTitleByIdUseCase,
                           ListTitlesUseCase listTitlesUseCase) {
        this.createTitleUseCase = createTitleUseCase;
        this.updateTitleUseCase = updateTitleUseCase;
        this.deleteTitleUseCase = deleteTitleUseCase;
        this.getTitleByIdUseCase = getTitleByIdUseCase;
        this.listTitlesUseCase = listTitlesUseCase;
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @Operation(
            summary = "Cadastrar filme, série ou anime",
            description = "Cria um novo título no catálogo, registra o autor via JWT (sub) e publica o evento TITLE_CREATED no Kafka. Exige role ADMIN ou EDITOR."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Título criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos ou JSON malformado",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão (requer ADMIN ou EDITOR)",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Gênero ou pessoa informada nos créditos não encontrado",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Regra de negócio violada (ex: filme sem duração)",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<TitleDetailResponse> create(@Valid @RequestBody CreateTitleRequest request) {
        var command = new CreateTitleUseCase.Command(
                request.originalTitle(),
                request.localizedTitle(),
                request.synopsis(),
                request.type(),
                request.status(),
                request.ageRating(),
                request.durationInMinutes(),
                request.releaseDate(),
                request.posterUrl(),
                request.bannerUrl(),
                request.genreIds(),
                toCreditInputs(request.credits())
        );

        Title created = createTitleUseCase.execute(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(TitleDetailResponse.from(created));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(
            summary = "Atualizar título existente",
            description = "Atualiza dados do título, atualiza auditoria (updatedBy), invalida o cache Redis e publica TITLE_UPDATED no Kafka. Exige role ADMIN ou EDITOR."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Título atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão (requer ADMIN ou EDITOR)",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título, gênero ou pessoa não encontrado",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Regra de negócio violada",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<TitleDetailResponse> update(@PathVariable UUID id,
                                                      @Valid @RequestBody UpdateTitleRequest request) {
        var command = new UpdateTitleUseCase.Command(
                id,
                request.originalTitle(),
                request.localizedTitle(),
                request.synopsis(),
                request.status(),
                request.ageRating(),
                request.durationInMinutes(),
                request.releaseDate(),
                request.posterUrl(),
                request.bannerUrl(),
                request.genreIds(),
                toCreditInputs(request.credits())
        );

        Title updated = updateTitleUseCase.execute(command);
        return ResponseEntity.ok(TitleDetailResponse.from(updated));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar título completo por ID",
            description = "Retorna os detalhes do título, temporadas, episódios, créditos e auditoria (com cache-aside no Redis). Endpoint público."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Título encontrado"),
            @ApiResponse(responseCode = "400", description = "UUID inválido",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título não encontrado ou excluído",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<TitleDetailResponse> getById(@PathVariable UUID id) {
        Title title = getTitleByIdUseCase.execute(id);
        return ResponseEntity.ok(TitleDetailResponse.from(title));
    }

    @GetMapping
    @Operation(
            summary = "Listar títulos paginados",
            description = "Lista títulos ativos com filtros opcionais por tipo (MOVIE, SERIES, ANIME), status, slug do gênero e busca textual. Endpoint público."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista paginada retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Parâmetros de filtro inválidos",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PageResult<TitleSummaryResponse>> listAll(
            @RequestParam(required = false) MediaType type,
            @RequestParam(required = false) MediaStatus status,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResult<Title> result = listTitlesUseCase.execute(type, status, genre, search, new PageQuery(page, size));
        PageResult<TitleSummaryResponse> response = new PageResult<>(
                result.items().stream().map(TitleSummaryResponse::from).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(
            summary = "Excluir título logicamente (Soft Delete)",
            description = "Marca o título, suas temporadas e episódios como excluídos, invalida cache Redis e publica TITLE_DELETED no Kafka. Exige role ADMIN ou EDITOR."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Título excluído com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Usuário sem permissão (requer ADMIN ou EDITOR)",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Título não encontrado",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteTitleUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private List<CreditResolver.CreditInput> toCreditInputs(List<CreditRequest> requests) {
        if (requests == null) return List.of();
        return requests.stream()
                .map(c -> new CreditResolver.CreditInput(c.personId(), c.role(), c.characterName(), c.displayOrder()))
                .toList();
    }
}