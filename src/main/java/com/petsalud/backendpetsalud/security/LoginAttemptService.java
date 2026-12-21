package com.petsalud.backendpetsalud.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Proteccion contra fuerza bruta: tras N intentos fallidos consecutivos el email
 * queda bloqueado durante M minutos (OWASP A07 - Identification and Authentication Failures).
 * Implementacion en memoria, suficiente para una instancia; en un despliegue con
 * varias replicas se reemplazaria por un almacen compartido (p. ej. Redis).
 */
@Service
public class LoginAttemptService {

    private final int maxIntentos;
    private final Duration duracionBloqueo;
    private final Clock clock;
    private final Map<String, Registro> registros = new ConcurrentHashMap<>();

    public LoginAttemptService(@Value("${petsalud.security.login.max-intentos}") int maxIntentos,
                               @Value("${petsalud.security.login.minutos-bloqueo}") long minutosBloqueo,
                               Clock clock) {
        this.maxIntentos = maxIntentos;
        this.duracionBloqueo = Duration.ofMinutes(minutosBloqueo);
        this.clock = clock;
    }

    public void registrarFallo(String email) {
        registros.compute(clave(email), (k, r) -> {
            Registro actual = (r == null || r.expirado(clock.instant())) ? new Registro(0, null) : r;
            int fallos = actual.fallos() + 1;
            Instant bloqueadoHasta = fallos >= maxIntentos ? clock.instant().plus(duracionBloqueo) : null;
            return new Registro(fallos, bloqueadoHasta);
        });
    }

    public void registrarExito(String email) {
        registros.remove(clave(email));
    }

    public boolean estaBloqueado(String email) {
        Registro r = registros.get(clave(email));
        return r != null && r.bloqueadoHasta() != null && clock.instant().isBefore(r.bloqueadoHasta());
    }

    public long minutosRestantes(String email) {
        Registro r = registros.get(clave(email));
        if (r == null || r.bloqueadoHasta() == null) {
            return 0;
        }
        long segundos = Duration.between(clock.instant(), r.bloqueadoHasta()).getSeconds();
        return Math.max(1, (segundos + 59) / 60);
    }

    private static String clave(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private record Registro(int fallos, Instant bloqueadoHasta) {
        boolean expirado(Instant ahora) {
            return bloqueadoHasta != null && !ahora.isBefore(bloqueadoHasta);
        }
    }
}
