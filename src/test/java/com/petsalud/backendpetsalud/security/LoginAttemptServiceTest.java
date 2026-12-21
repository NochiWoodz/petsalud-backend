package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.support.Datos;
import com.petsalud.backendpetsalud.support.RelojMutable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptServiceTest {

    private RelojMutable reloj;
    private LoginAttemptService servicio;

    @BeforeEach
    void setUp() {
        reloj = new RelojMutable(Instant.parse("2027-01-11T12:00:00Z"), Datos.ZONA);
        servicio = new LoginAttemptService(5, 15, reloj);
    }

    @Test
    @DisplayName("Bloquea la cuenta al quinto intento fallido")
    void bloqueaTrasCincoFallos() {
        for (int i = 0; i < 4; i++) {
            servicio.registrarFallo("cliente@petsalud.cl");
        }
        assertThat(servicio.estaBloqueado("cliente@petsalud.cl")).isFalse();

        servicio.registrarFallo("CLIENTE@petsalud.cl"); // no distingue mayusculas

        assertThat(servicio.estaBloqueado("cliente@petsalud.cl")).isTrue();
        assertThat(servicio.minutosRestantes("cliente@petsalud.cl")).isEqualTo(15);
    }

    @Test
    @DisplayName("El bloqueo expira despues de 15 minutos")
    void bloqueoExpira() {
        for (int i = 0; i < 5; i++) {
            servicio.registrarFallo("a@petsalud.cl");
        }
        reloj.avanzar(Duration.ofMinutes(15).plusSeconds(1));

        assertThat(servicio.estaBloqueado("a@petsalud.cl")).isFalse();
    }

    @Test
    @DisplayName("Un login exitoso reinicia el contador")
    void exitoReinicia() {
        for (int i = 0; i < 4; i++) {
            servicio.registrarFallo("b@petsalud.cl");
        }
        servicio.registrarExito("b@petsalud.cl");
        servicio.registrarFallo("b@petsalud.cl");

        assertThat(servicio.estaBloqueado("b@petsalud.cl")).isFalse();
    }
}
