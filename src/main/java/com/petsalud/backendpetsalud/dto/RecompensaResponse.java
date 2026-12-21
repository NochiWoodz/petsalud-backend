package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.TipoMovimientoPuntos;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "recompensas", itemRelation = "recompensa")
public record RecompensaResponse(
        Long id,
        Integer puntos,
        String descripcion,
        TipoMovimientoPuntos tipo,
        LocalDateTime fecha,
        Long usuarioId) {

    public static RecompensaResponse from(Recompensa r) {
        return new RecompensaResponse(r.getId(), r.getPuntos(), r.getDescripcion(), r.getTipo(),
                r.getFecha(), r.getUsuario().getId());
    }
}
