package br.com.rfsoft.camelocare.client.dto;

import br.com.rfsoft.camelocare.client.entity.Equipment;
import br.com.rfsoft.camelocare.client.enums.EquipmentType;

import java.time.LocalDateTime;

public record EquipmentResponse(Long id, Long cyclistId, String name, EquipmentType type, String brand, String model,
                                LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static EquipmentResponse from(Equipment value) {
        return new EquipmentResponse(value.getId(), value.getCyclist().getId(), value.getName(), value.getType(), value.getBrand(), value.getModel(),
                value.getCreatedAt(), value.getUpdatedAt());
    }
}
