package com.petsalud.backendpetsalud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos de contacto editables. Email, contrasena y rol no se modifican por esta via. */
public record ActualizarUsuarioRequest(
        @NotBlank @Size(max = 60) String nombre,
        @Size(max = 60) String apellido,
        @Pattern(regexp = "^\\+?[0-9 ]{8,15}$", message = "formato de telefono invalido") String telefono,
        @Size(max = 150) String direccion) {
}
