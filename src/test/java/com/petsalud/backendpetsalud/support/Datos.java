package com.petsalud.backendpetsalud.support;

import com.petsalud.backendpetsalud.entity.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Fabrica de objetos de prueba (Object Mother) para mantener los tests legibles. */
public final class Datos {

    public static final ZoneId ZONA = ZoneId.of("America/Santiago");
    /** Lunes 11-01-2027 09:00 hora de Chile (UTC-3 en verano). */
    public static final Clock RELOJ = Clock.fixed(Instant.parse("2027-01-11T12:00:00Z"), ZONA);
    public static final LocalDateTime AHORA = LocalDateTime.now(RELOJ);

    private Datos() {
    }

    public static Usuario usuario(Long id, Rol rol) {
        return Usuario.builder().id(id).email("u" + id + "@petsalud.cl").password("hash")
                .nombre("Nombre" + id).apellido("Apellido").rol(rol).activo(true).fechaRegistro(AHORA).build();
    }

    public static Mascota mascota(Long id, Usuario propietario) {
        return Mascota.builder().id(id).nombre("Luna").especie("Perro").raza("Golden").sexo("Hembra")
                .propietario(propietario).build();
    }

    public static Producto producto(Long id, int precio, int stock, int minimo) {
        return Producto.builder().id(id).nombre("Producto " + id).precio(BigDecimal.valueOf(precio))
                .stock(stock).stockMinimo(minimo).categoria("Alimentos").build();
    }

    public static Cita cita(Long id, Mascota mascota, Usuario vet, EstadoCita estado) {
        return Cita.builder().id(id).mascota(mascota).veterinario(vet).estado(estado)
                .fechaHora(AHORA.plusDays(1).withHour(10).withMinute(0)).motivo("Control").fechaCreacion(AHORA).build();
    }
}
