package br.com.rfsoft.camelocare.client.controller;

import br.com.rfsoft.camelocare.client.dto.EquipmentRequest;
import br.com.rfsoft.camelocare.client.dto.EquipmentResponse;
import br.com.rfsoft.camelocare.client.service.EquipmentService;
import jakarta.validation.Valid;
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

    @PostMapping(CYCLIST_EQUIPMENT)
    public ResponseEntity<EquipmentResponse> create(@PathVariable Long cyclistId, @Valid @RequestBody EquipmentRequest request) {
        EquipmentResponse response = EquipmentResponse.from(service.create(cyclistId, request.toCommand()));
        return ResponseEntity.created(URI.create("/api/v1" + EQUIPMENT + "/" + response.id())).body(response);
    }

    @GetMapping(CYCLIST_EQUIPMENT)
    public List<EquipmentResponse> findByCyclistId(@PathVariable Long cyclistId) {
        return service.findByCyclistId(cyclistId).stream().map(EquipmentResponse::from).toList();
    }

    @GetMapping(EQUIPMENT + "/{id}")
    public EquipmentResponse findById(@PathVariable Long id) {
        return EquipmentResponse.from(service.findById(id));
    }

    @PutMapping(EQUIPMENT + "/{id}")
    public EquipmentResponse update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return EquipmentResponse.from(service.update(id, request.toCommand()));
    }
}
