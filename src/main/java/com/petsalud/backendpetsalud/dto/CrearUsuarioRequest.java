package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/** Alta de usuarios por un administrador (permite asignar rol, p. ej. VETERINARIO). */
@Schema(description = "Alta de usuario por un administrador")
public record CrearUsuarioRequest(
        @Schema(example = "dra.perez@petsalud.cl") @NotBlank @Email @Size(max = 120) String email,
        @NotBlank
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
                message = "debe tener entre 8 y 64 caracteres e incluir letras y numeros")
        String password,
        @Schema(example = "Fernanda") @NotBlank @Size(max = 60) String nombre,
        @Schema(example = "Perez") @Size(max = 60) String apellido,
        @Pattern(regexp = "^\\+?[0-9 ]{8,15}$", message = "formato de telefono invalido") String telefono,
        @Size(max = 150) String direccion,
        @Schema(example = "VETERINARIO") @NotNull Rol rol) {
}
