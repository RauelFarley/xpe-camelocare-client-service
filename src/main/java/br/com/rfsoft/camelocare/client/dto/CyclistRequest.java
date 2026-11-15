package br.com.rfsoft.camelocare.client.dto;

import br.com.rfsoft.camelocare.client.service.command.CyclistCommand;
import jakarta.validation.constraints.NotBlank;

public record CyclistRequest(@NotBlank String name, @NotBlank String cpf, @NotBlank String email, String phone) {

    public CyclistCommand toCommand() {
        return new CyclistCommand(name, cpf, email, phone);
    }
}
