package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificacionRequest(
        @Schema(example = "20% de descuento en Bravecto durante enero") @NotBlank @Size(max = 500) String mensaje,
        @Schema(example = "PROMOCION") @NotNull TipoNotificacion tipo) {
}
