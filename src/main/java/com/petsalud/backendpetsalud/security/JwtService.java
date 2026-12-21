package com.petsalud.backendpetsalud.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

/**
 * Emision y validacion de JSON Web Tokens firmados con HMAC-SHA (JJWT 0.12).
 * <ul>
 *   <li>La clave se lee desde configuracion/variable de entorno (JWT_SECRET), nunca en el codigo.</li>
 *   <li>Se valida firma, emisor (iss) y expiracion (exp).</li>
 *   <li>El token solo contiene datos minimos (email, id y rol): sin datos personales sensibles.</li>
 * </ul>
 */
@Service
public class JwtService {

    public static final String CLAIM_ROL = "rol";
    public static final String CLAIM_UID = "uid";

    private final SecretKey clave;
    private final Duration expiracion;
    private final String emisor;
    private final Clock clock;

    public JwtService(@Value("${petsalud.security.jwt.secret}") String secretoBase64,
                      @Value("${petsalud.security.jwt.expiration-minutes}") long minutosExpiracion,
                      @Value("${petsalud.security.jwt.issuer}") String emisor,
                      Clock clock) {
        byte[] bytes = Decoders.BASE64.decode(secretoBase64);
        if (bytes.length < 32) {
            throw new IllegalStateException("La clave JWT debe tener al menos 256 bits");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.expiracion = Duration.ofMinutes(minutosExpiracion);
        this.emisor = emisor;
        this.clock = clock;
    }

    public String generarToken(UsuarioDetails usuario) {
        Instant ahora = clock.instant();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(emisor)
                .subject(usuario.getUsername())
                .claim(CLAIM_UID, usuario.getId())
                .claim(CLAIM_ROL, usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracion)))
                .signWith(clave)
                .compact();
    }

    /**
     * Valida el token y devuelve el email (subject) si es correcto.
     * Cualquier problema (firma alterada, expirado, emisor distinto, mal formado) devuelve vacio.
     */
    public Optional<String> validarYObtenerEmail(String token) {
        try {
            return Optional.ofNullable(parsear(token).getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public long getExpiracionSegundos() {
        return expiracion.toSeconds();
    }

    Claims parsear(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .requireIssuer(emisor)
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
