package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemVentaRequest(
        @Schema(example = "1") @NotNull Long productoId,
        @Schema(example = "2") @NotNull @Positive @Max(100) Integer cantidad) {
}
