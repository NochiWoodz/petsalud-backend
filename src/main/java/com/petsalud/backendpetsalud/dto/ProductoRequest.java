package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Datos de un producto del inventario")
public record ProductoRequest(
        @Schema(example = "Royal Canin Medium Adult 15kg") @NotBlank @Size(max = 120) String nombre,
        @Schema(example = "Alimento seco para perros adultos de raza mediana") @Size(max = 300) String descripcion,
        @Schema(example = "54990") @NotNull @DecimalMin(value = "0.0", inclusive = false) @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @Schema(example = "40") @NotNull @PositiveOrZero Integer stock,
        @Schema(example = "10") @NotNull @PositiveOrZero Integer stockMinimo,
        @Schema(example = "Alimentos") @NotBlank @Size(max = 40) String categoria) {
}
