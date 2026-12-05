package search.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import search.dto.request.SearchFilterRequest;
import search.dto.response.SearchPageResponse;
import search.dto.response.TitleDetailResponse;
import search.dto.response.TitleSummaryResponse;
import search.model.TitleType;
import search.service.SearchQueryService;

@Validated
@RestController
@RequestMapping(value = "/api/v1/search", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(
        name = "Search & Discovery",
        description = "API pública e reativa para busca textual ponderada, filtros combinados, detalhes de obras, tendências (Top 10) e autocompletar."
)
public class SearchController {

    private final SearchQueryService searchQueryService;

    @GetMapping
    @Operation(
            summary = "Buscar títulos com filtros e paginação",
            description = "Realiza busca textual ponderada (título localizado, título original, elenco/direção, gênero e sinopse) "
                    + "combinada com filtros exatos e de intervalo, utilizando índices compostos (ESR) no MongoDB e cache reativo no Redis."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Página de resultados retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = SearchPageResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parâmetros de consulta ou paginação inválidos",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno ao processar a busca",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    public Mono<SearchPageResponse<TitleSummaryResponse>> search(
            @Parameter(
                    description = "Termo de busca livre (nome da obra, diretor, ator, personagem, gênero ou palavras da sinopse)",
                    example = "Oppenheimer"
            )
            @RequestParam(required = false) String query,

            @Parameter(
                    description = "Tipo da obra audiovisual",
                    example = "MOVIE"
            )
            @RequestParam(required = false) TitleType type,

            @Parameter(
                    description = "Slug normalizado do gênero",
                    example = "drama"
            )
            @RequestParam(required = false) String genreSlug,

            @Parameter(
                    description = "Classificação indicativa da obra",
                    example = "AGE_16"
            )
            @RequestParam(required = false) String ageRating,

            @Parameter(
                    description = "Ano inicial de lançamento (inclusivo)",
                    example = "2008"
            )
            @RequestParam(required = false) Integer releaseYearFrom,

            @Parameter(
                    description = "Ano final de lançamento (inclusivo)",
                    example = "2026"
            )
            @RequestParam(required = false) Integer releaseYearTo,

            @Parameter(
                    description = "Critério de ordenação dos resultados (RELEVANCE, POPULARITY, RATING, RELEASE_DATE_DESC)",
                    example = "RELEVANCE"
            )
            @RequestParam(defaultValue = "RELEVANCE") SearchFilterRequest.SortBy sortBy,

            @Parameter(
                    description = "Número da página (base 0)",
                    example = "0"
            )
            @RequestParam(defaultValue = "0") @Min(0) Integer page,

            @Parameter(
                    description = "Quantidade máxima de itens por página (entre 1 e 50)",
                    example = "20"
            )
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) Integer size
    ) {
        SearchFilterRequest filter = new SearchFilterRequest(
                query,
                type,
                genreSlug,
                ageRating,
                releaseYearFrom,
                releaseYearTo,
                sortBy,
                page,
                size
        );
        return searchQueryService.search(filter);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obter detalhes completos de um título",
            description = "Retorna todas as informações indexadas de um filme ou série (incluindo temporadas ativas, episódios, créditos e métricas de avaliação), "
                    + "utilizando Cache-Aside no Redis com Circuit Breaker e incrementando a popularidade de busca de forma assíncrona."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Detalhes do título encontrados com sucesso",
                    content = @Content(schema = @Schema(implementation = TitleDetailResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Título não encontrado no índice de busca",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno ao consultar os detalhes do título",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    public Mono<TitleDetailResponse> findById(
            @Parameter(
                    description = "Identificador único (UUIDv7) do filme ou série",
                    required = true,
                    example = "01950000-0000-7000-8000-000000000201"
            )
            @PathVariable String id
    ) {
        return searchQueryService.findById(id);
    }

    @GetMapping("/trending")
    @Operation(
            summary = "Listar Top 10 títulos em alta",
            description = "Retorna os 10 títulos mais populares com base na contagem de buscas recentes e avaliações consolidadas."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista Top 10 retornada com sucesso",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TitleSummaryResponse.class)))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno ao carregar tendências",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    public Flux<TitleSummaryResponse> getTrendingTop10() {
        return searchQueryService.getTrendingTop10();
    }

    @GetMapping("/autocomplete")
    @Operation(
            summary = "Sugestões de autocompletar por prefixo",
            description = "Retorna até 8 sugestões rápidas de títulos localizados que iniciam com o prefixo digitado (mínimo de 2 caracteres)."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de sugestões retornada com sucesso",
                    content = @Content(
                            array = @ArraySchema(schema = @Schema(type = "string")),
                            examples = @ExampleObject(
                                    name = "ExemploBreaking",
                                    value = "[\"Breaking Bad: A Química do Mal\"]"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parâmetro 'prefix' ausente na requisição",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))
            )
    })
    public Flux<String> autocomplete(
            @Parameter(
                    description = "Prefixo digitado pelo usuário (mínimo 2 caracteres para retornar resultados)",
                    required = true,
                    example = "Break"
            )
            @RequestParam String prefix
    ) {
        return searchQueryService.autocomplete(prefix);
    }
}
