package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.TipoRegistroMedico;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Relation(collectionRelation = "expedientes", itemRelation = "expediente")
public record ExpedienteResponse(
        Long id,
        LocalDateTime fecha,
        TipoRegistroMedico tipo,
        String descripcion,
        String diagnostico,
        String tratamiento,
        String resultadoLaboratorio,
        LocalDate proximoControl,
        Long mascotaId,
        String mascotaNombre,
        Long veterinarioId,
        String veterinarioNombre) {

    public static ExpedienteResponse from(ExpedienteMedico e) {
        return new ExpedienteResponse(e.getId(), e.getFecha(), e.getTipo(), e.getDescripcion(),
                e.getDiagnostico(), e.getTratamiento(), e.getResultadoLaboratorio(), e.getProximoControl(),
                e.getMascota().getId(), e.getMascota().getNombre(),
                e.getVeterinario().getId(), e.getVeterinario().getNombreCompleto());
    }
}
