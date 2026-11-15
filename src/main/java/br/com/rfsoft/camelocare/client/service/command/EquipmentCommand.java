package br.com.rfsoft.camelocare.client.service.command;

import br.com.rfsoft.camelocare.client.enums.EquipmentType;

public record EquipmentCommand(String name, EquipmentType type, String brand, String model) {
}
