package catalog_service.infrastructure.adapter.in.web.controller;

import catalog_service.application.usecase.person.*;
import catalog_service.domain.model.Person;
import catalog_service.domain.pagination.PageQuery;
import catalog_service.domain.pagination.PageResult;
import catalog_service.infrastructure.adapter.in.web.dto.person.PersonRequest;
import catalog_service.infrastructure.adapter.in.web.dto.person.PersonResponse;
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
@RequestMapping("/api/v1/people")
@Tag(name = "Pessoas (Elenco e Equipe)", description = "Cadastro de atores, dubladores, diretores e roteiristas")
public class PersonController {

    private final CreatePersonUseCase createPersonUseCase;
    private final UpdatePersonUseCase updatePersonUseCase;
    private final GetPersonByIdUseCase getPersonByIdUseCase;
    private final ListPeopleUseCase listPeopleUseCase;
    private final DeletePersonUseCase deletePersonUseCase;

    public PersonController(CreatePersonUseCase createPersonUseCase,
                            UpdatePersonUseCase updatePersonUseCase,
                            GetPersonByIdUseCase getPersonByIdUseCase,
                            ListPeopleUseCase listPeopleUseCase,
                            DeletePersonUseCase deletePersonUseCase) {
        this.createPersonUseCase = createPersonUseCase;
        this.updatePersonUseCase = updatePersonUseCase;
        this.getPersonByIdUseCase = getPersonByIdUseCase;
        this.listPeopleUseCase = listPeopleUseCase;
        this.deletePersonUseCase = deletePersonUseCase;
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Cadastrar pessoa", description = "Cadastra ator, dublador, diretor ou roteirista. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pessoa cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (ex: data de nascimento futura)", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PersonResponse> create(@Valid @RequestBody PersonRequest request) {
        var command = new CreatePersonUseCase.Command(
                request.name(), request.bio(), request.birthDate(), request.photoUrl()
        );
        Person created = createPersonUseCase.execute(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(PersonResponse.from(created));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Atualizar pessoa", description = "Atualiza dados cadastrais de uma pessoa. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PersonResponse> update(@PathVariable UUID id, @Valid @RequestBody PersonRequest request) {
        var command = new UpdatePersonUseCase.Command(
                id, request.name(), request.bio(), request.birthDate(), request.photoUrl()
        );
        Person updated = updatePersonUseCase.execute(command);
        return ResponseEntity.ok(PersonResponse.from(updated));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pessoa por ID", description = "Retorna o perfil de uma pessoa. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<PersonResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(PersonResponse.from(getPersonByIdUseCase.execute(id)));
    }

    @GetMapping
    @Operation(summary = "Listar pessoas paginadas", description = "Lista pessoas com filtro opcional por nome. Endpoint público.")
    @ApiResponse(responseCode = "200", description = "Lista paginada retornada com sucesso")
    public ResponseEntity<PageResult<PersonResponse>> listAll(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageResult<Person> result = listPeopleUseCase.execute(name, new PageQuery(page, size));
        PageResult<PersonResponse> response = new PageResult<>(
                result.items().stream().map(PersonResponse::from).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Remover pessoa", description = "Remove pessoa não vinculada a créditos de títulos ou episódios. Requer role ADMIN ou EDITOR.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pessoa removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Pessoa não encontrada", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "422", description = "Pessoa vinculada a elencos ou equipes existentes", content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deletePersonUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
