package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoCitaRequest(
        @Schema(example = "CONFIRMADA") @NotNull EstadoCita estado) {
}
