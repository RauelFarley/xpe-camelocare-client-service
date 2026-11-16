package br.com.rfsoft.camelocare.client.controller;

import br.com.rfsoft.camelocare.client.dto.EquipmentRequest;
import br.com.rfsoft.camelocare.client.dto.EquipmentResponse;
import br.com.rfsoft.camelocare.client.service.EquipmentService;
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
@RequestMapping("/api/v1")
public class EquipmentController {

    private static final String EQUIPMENT = "/equipment";
    private static final String CYCLIST_EQUIPMENT = "/cyclists/{cyclistId}/equipment";
    private final EquipmentService service;

    public EquipmentController(EquipmentService service) {
        this.service = service;
    }

    @Operation(tags = "Equipment", summary = "Cadastrar equipamento",
            description = "O equipamento pertence ao ciclista da URI.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Recurso criado", useReturnTypeSchema = true,
                            headers = @Header(name = "Location", description = "URI do recurso criado",
                                    schema = @Schema(type = "string", format = "uri-reference"))),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Recurso inexistente",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @PostMapping(CYCLIST_EQUIPMENT)
    public ResponseEntity<EquipmentResponse> create(@PathVariable Long cyclistId, @Valid @RequestBody EquipmentRequest request) {
        EquipmentResponse response = EquipmentResponse.from(service.create(cyclistId, request.toCommand()));
        return ResponseEntity.created(URI.create("/api/v1" + EQUIPMENT + "/" + response.id())).body(response);
    }

    @Operation(tags = "Equipment", summary = "Listar equipamentos do ciclista",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Operação concluída", useReturnTypeSchema = true),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Recurso inexistente",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @GetMapping(CYCLIST_EQUIPMENT)
    public List<EquipmentResponse> findByCyclistId(@PathVariable Long cyclistId) {
        return service.findByCyclistId(cyclistId).stream().map(EquipmentResponse::from).toList();
    }

    @Operation(tags = "Equipment", summary = "Consultar equipamento",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Operação concluída", useReturnTypeSchema = true),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Recurso inexistente",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @GetMapping(EQUIPMENT + "/{id}")
    public EquipmentResponse findById(@PathVariable Long id) {
        return EquipmentResponse.from(service.findById(id));
    }

    @Operation(tags = "Equipment", summary = "Atualizar equipamento",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Operação concluída", useReturnTypeSchema = true),
                    @ApiResponse(responseCode = "400", description = "Entrada ou regra de negócio inválida",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class))),
                    @ApiResponse(responseCode = "404", description = "Recurso inexistente",
                            content = @Content(mediaType = "application/problem+json",
                                    schema = @Schema(implementation = ProblemDetail.class)))
            })
    @PutMapping(EQUIPMENT + "/{id}")
    public EquipmentResponse update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return EquipmentResponse.from(service.update(id, request.toCommand()));
    }
}
