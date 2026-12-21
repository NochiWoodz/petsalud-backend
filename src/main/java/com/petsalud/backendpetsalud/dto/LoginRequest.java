package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales de inicio de sesion")
public record LoginRequest(
        @Schema(example = "cliente@petsalud.cl")
        @NotBlank @Email String email,
        @Schema(example = "Cliente123!")
        @NotBlank String password) {
}
