package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Registro publico de clientes. No incluye el rol: todo auto-registro es CLIENTE,
 * corrigiendo la escalada de privilegios del proyecto base (cualquiera podia registrarse como ADMIN).
 */
@Schema(description = "Datos para registrar una cuenta de cliente")
public record RegistroRequest(
        @Schema(example = "nuevo.cliente@correo.cl")
        @NotBlank @Email @Size(max = 120) String email,

        @Schema(example = "Segura2026", description = "Minimo 8 caracteres, con al menos una letra y un numero")
        @NotBlank
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
                message = "debe tener entre 8 y 64 caracteres e incluir letras y numeros")
        String password,

        @Schema(example = "Camila") @NotBlank @Size(max = 60) String nombre,
        @Schema(example = "Rojas") @Size(max = 60) String apellido,
        @Schema(example = "+56912345678")
        @Pattern(regexp = "^\\+?[0-9 ]{8,15}$", message = "formato de telefono invalido") String telefono,
        @Schema(example = "Av. Providencia 1234, Santiago") @Size(max = 150) String direccion) {
}
