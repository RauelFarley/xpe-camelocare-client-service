package br.com.rfsoft.camelocare.client.dto;

import br.com.rfsoft.camelocare.client.entity.Cyclist;

import java.time.LocalDateTime;

public record CyclistResponse(Long id, String name, String cpf, String email, String phone,
                                LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static CyclistResponse from(Cyclist value) {
        return new CyclistResponse(value.getId(), value.getName(), value.getCpf(), value.getEmail(), value.getPhone(),
                value.getCreatedAt(), value.getUpdatedAt());
    }
}
