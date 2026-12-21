package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.TipoRegistroMedico;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Nuevo registro del historial medico")
public record ExpedienteRequest(
        @Schema(example = "1") @NotNull Long mascotaId,
        @Schema(example = "VACUNACION") @NotNull TipoRegistroMedico tipo,
        @Schema(example = "Vacuna sextuple, segunda dosis") @NotBlank @Size(max = 500) String descripcion,
        @Size(max = 1000) String diagnostico,
        @Size(max = 1000) String tratamiento,
        @Size(max = 1000) String resultadoLaboratorio,
        @Schema(example = "2027-06-15", description = "Genera un recordatorio automatico para el dueno")
        @Future LocalDate proximoControl) {
}
