package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Rol;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token JWT emitido tras un login exitoso")
public record TokenResponse(
        @Schema(description = "JWT firmado (HMAC-SHA)") String token,
        @Schema(example = "Bearer") String tipo,
        @Schema(description = "Segundos de validez", example = "3600") long expiraEnSegundos,
        Long usuarioId,
        String email,
        Rol rol) {
}
