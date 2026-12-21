package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Compra de productos; el comprador es el usuario autenticado")
public record VentaRequest(
        @NotEmpty @Size(max = 50) List<@Valid ItemVentaRequest> items) {
}
