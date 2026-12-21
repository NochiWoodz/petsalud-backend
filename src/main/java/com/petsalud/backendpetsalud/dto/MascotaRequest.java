package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Datos de una mascota")
public record MascotaRequest(
        @Schema(example = "Luna") @NotBlank @Size(max = 60) String nombre,
        @Schema(example = "Perro") @NotBlank @Size(max = 40) String especie,
        @Schema(example = "Golden Retriever") @Size(max = 60) String raza,
        @Schema(example = "2021-05-10") @PastOrPresent LocalDate fechaNacimiento,
        @Schema(example = "Hembra") @Pattern(regexp = "^(Macho|Hembra)$", message = "debe ser Macho o Hembra") String sexo,
        @Schema(description = "Obligatorio solo cuando registra personal de la clinica; un cliente registra a su nombre")
        Long propietarioId) {
}
