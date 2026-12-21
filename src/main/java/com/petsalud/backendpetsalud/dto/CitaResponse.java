package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.EstadoCita;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "citas", itemRelation = "cita")
public record CitaResponse(
        Long id,
        LocalDateTime fechaHora,
        EstadoCita estado,
        String motivo,
        Long mascotaId,
        String mascotaNombre,
        Long propietarioId,
        Long veterinarioId,
        String veterinarioNombre) {

    public static CitaResponse from(Cita c) {
        return new CitaResponse(c.getId(), c.getFechaHora(), c.getEstado(), c.getMotivo(),
                c.getMascota().getId(), c.getMascota().getNombre(),
                c.getMascota().getPropietario().getId(),
                c.getVeterinario().getId(), c.getVeterinario().getNombreCompleto());
    }
}
