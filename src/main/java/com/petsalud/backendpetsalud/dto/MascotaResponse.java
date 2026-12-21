package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Mascota;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;

@Relation(collectionRelation = "mascotas", itemRelation = "mascota")
public record MascotaResponse(
        Long id,
        String nombre,
        String especie,
        String raza,
        LocalDate fechaNacimiento,
        String sexo,
        Long propietarioId,
        String propietarioNombre) {

    public static MascotaResponse from(Mascota m) {
        return new MascotaResponse(m.getId(), m.getNombre(), m.getEspecie(), m.getRaza(),
                m.getFechaNacimiento(), m.getSexo(),
                m.getPropietario().getId(), m.getPropietario().getNombreCompleto());
    }
}
