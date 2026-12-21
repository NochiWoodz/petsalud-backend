package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.support.Datos;
import com.petsalud.backendpetsalud.support.RelojMutable;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRETO = "KbPRXabRjajquWGpBt83VdmuDqWBRitl76FN8gArKu0YeNgGzpRRIlZ0zo9pPqgZ";
    private static final String OTRO_SECRETO = "MB8OgUKLMNuxIGjy5gPa24okhLcEYJBKWyM5NBYhaO874cS5OTsT33yuLFIHCHgW";

    private RelojMutable reloj;
    private JwtService jwtService;
    private UsuarioDetails usuario;

    @BeforeEach
    void setUp() {
        reloj = new RelojMutable(Instant.parse("2027-01-11T12:00:00Z"), Datos.ZONA);
        jwtService = new JwtService(SECRETO, 60, "petsalud-backend", reloj);
        usuario = new UsuarioDetails(Datos.usuario(7L, Rol.VETERINARIO));
    }

    @Test
    @DisplayName("Genera un token valido con subject, rol, uid y expiracion de 60 minutos")
    void generaTokenConClaims() {
        String token = jwtService.generarToken(usuario);

        Claims claims = jwtService.parsear(token);
        assertThat(claims.getSubject()).isEqualTo("u7@petsalud.cl");
        assertThat(claims.get(JwtService.CLAIM_ROL, String.class)).isEqualTo("VETERINARIO");
        assertThat(claims.get(JwtService.CLAIM_UID, Long.class)).isEqualTo(7L);
        assertThat(claims.getIssuer()).isEqualTo("petsalud-backend");
        assertThat(Duration.between(claims.getIssuedAt().toInstant(), claims.getExpiration().toInstant()))
                .isEqualTo(Duration.ofMinutes(60));
        assertThat(jwtService.validarYObtenerEmail(token)).contains("u7@petsalud.cl");
    }

    @Test
    @DisplayName("Rechaza un token cuya firma fue alterada")
    void rechazaTokenAlterado() {
        String token = jwtService.generarToken(usuario);
        String alterado = token.substring(0, token.length() - 4) + (token.endsWith("AAAA") ? "BBBB" : "AAAA");

        assertThat(jwtService.validarYObtenerEmail(alterado)).isEmpty();
    }

    @Test
    @DisplayName("Rechaza un token expirado")
    void rechazaTokenExpirado() {
        String token = jwtService.generarToken(usuario);
        reloj.avanzar(Duration.ofMinutes(61));

        assertThat(jwtService.validarYObtenerEmail(token)).isEmpty();
    }

    @Test
    @DisplayName("Rechaza un token firmado con otra clave o con otro emisor")
    void rechazaOtraClaveUOtroEmisor() {
        String tokenOtraClave = new JwtService(OTRO_SECRETO, 60, "petsalud-backend", reloj).generarToken(usuario);
        String tokenOtroEmisor = new JwtService(SECRETO, 60, "sistema-externo", reloj).generarToken(usuario);

        assertThat(jwtService.validarYObtenerEmail(tokenOtraClave)).isEmpty();
        assertThat(jwtService.validarYObtenerEmail(tokenOtroEmisor)).isEmpty();
    }

    @Test
    @DisplayName("Rechaza basura y tokens vacios sin lanzar excepciones")
    void rechazaTokenMalFormado() {
        assertThat(jwtService.validarYObtenerEmail("no-es-un-jwt")).isEmpty();
        assertThat(jwtService.validarYObtenerEmail("")).isEmpty();
    }

    @Test
    @DisplayName("No arranca con una clave menor a 256 bits")
    void exigeClaveDe256Bits() {
        assertThatThrownBy(() -> new JwtService("c2hvcnQ=", 60, "petsalud-backend", reloj))
                .isInstanceOf(IllegalStateException.class);
    }
}
