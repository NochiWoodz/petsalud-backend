package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Abono o canje de puntos")
public record RecompensaRequest(
        @Schema(example = "100") @NotNull @Positive Integer puntos,
        @Schema(example = "Bonificacion campana de adopcion") @NotBlank @Size(max = 200) String descripcion) {
}
