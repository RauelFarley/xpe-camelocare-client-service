package br.com.rfsoft.camelocare.client.dto;

import br.com.rfsoft.camelocare.client.service.command.EquipmentCommand;
import br.com.rfsoft.camelocare.client.enums.EquipmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public record EquipmentRequest(@NotBlank String name, @NotNull @Schema(allowableValues = {"BICYCLE", "ELECTRIC_BICYCLE"}) EquipmentType type, String brand, String model) {

    public EquipmentCommand toCommand() {
        return new EquipmentCommand(name, type, brand, model);
    }
}
