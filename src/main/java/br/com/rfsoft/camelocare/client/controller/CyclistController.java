package br.com.rfsoft.camelocare.client.controller;

import br.com.rfsoft.camelocare.client.dto.CyclistRequest;
import br.com.rfsoft.camelocare.client.dto.CyclistResponse;
import br.com.rfsoft.camelocare.client.service.CyclistService;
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
@RequestMapping(CyclistController.PATH)
public class CyclistController {

    static final String PATH = "/api/v1/cyclists";
    private final CyclistService service;

    public CyclistController(CyclistService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CyclistResponse> create(@Valid @RequestBody CyclistRequest request) {
        CyclistResponse response = CyclistResponse.from(service.create(request.toCommand()));
        return ResponseEntity.created(URI.create(PATH + "/" + response.id())).body(response);
    }

    @GetMapping
    public List<CyclistResponse> findAll() {
        return service.findAll().stream().map(CyclistResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CyclistResponse findById(@PathVariable Long id) {
        return CyclistResponse.from(service.findById(id));
    }

    @PutMapping("/{id}")
    public CyclistResponse update(@PathVariable Long id, @Valid @RequestBody CyclistRequest request) {
        return CyclistResponse.from(service.update(id, request.toCommand()));
    }
}
