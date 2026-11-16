package br.com.rfsoft.camelocare.client.controller;

import br.com.rfsoft.camelocare.client.dto.CyclistRequest;
import br.com.rfsoft.camelocare.client.dto.CyclistResponse;
import br.com.rfsoft.camelocare.client.service.CyclistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(CyclistController.PATH)
public class CyclistController {

    static final String PATH = "/api/v1/cyclists";
    private final CyclistService service;

    public CyclistController(CyclistService service) {
        this.service = service;
    }

    @Operation(tags = "Cyclists", summary = "Cadastrar ciclista",
            description = "CPF e e-mail válidos e únicos.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Recurso criado", useReturnTypeSchema = true,
                            headers = @Header(name = "Location", description = "URI do recurso criado",
                                    schema = @Schema(type = "string", format = "uri-reference"))),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflito de unicidade",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @PostMapping
    public ResponseEntity<CyclistResponse> create(@Valid @RequestBody CyclistRequest request) {
        CyclistResponse response = CyclistResponse.from(service.create(request.toCommand()));
        return ResponseEntity.created(URI.create(PATH + "/" + response.id())).body(response);
    }

    @Operation(tags = "Cyclists", summary = "Listar ciclistas",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Operação concluída", useReturnTypeSchema = true)
            })
    @GetMapping
    public List<CyclistResponse> findAll() {
        return service.findAll().stream().map(CyclistResponse::from).toList();
    }

    @Operation(tags = "Cyclists", summary = "Consultar ciclista",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Operação concluída", useReturnTypeSchema = true),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Recurso inexistente",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @GetMapping("/{id}")
    public CyclistResponse findById(@PathVariable Long id) {
        return CyclistResponse.from(service.findById(id));
    }

    @Operation(tags = "Cyclists", summary = "Atualizar ciclista",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Operação concluída", useReturnTypeSchema = true),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Recurso inexistente",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "409", description = "Conflito de unicidade",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @PutMapping("/{id}")
    public CyclistResponse update(@PathVariable Long id, @Valid @RequestBody CyclistRequest request) {
        return CyclistResponse.from(service.update(id, request.toCommand()));
    }
}
