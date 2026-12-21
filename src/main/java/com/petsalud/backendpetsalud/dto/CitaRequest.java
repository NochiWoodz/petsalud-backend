package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * Mejora: el proyecto base recibia la cita por query params y parseaba la fecha
 * a mano (error 500 ante un formato invalido). Ahora es un cuerpo JSON validado.
 */
@Schema(description = "Solicitud de agendamiento de cita")
public record CitaRequest(
        @Schema(example = "1") @NotNull Long mascotaId,
        @Schema(example = "2") @NotNull Long veterinarioId,
        @Schema(example = "2027-01-15T10:30:00", description = "Bloques de 30 minutos entre 09:00 y 17:30")
        @NotNull @Future LocalDateTime fechaHora,
        @Schema(example = "Control anual y vacuna antirrabica") @NotBlank @Size(max = 200) String motivo) {
}
