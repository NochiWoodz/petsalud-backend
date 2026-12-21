package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "notificaciones", itemRelation = "notificacion")
public record NotificacionResponse(
        Long id,
        String mensaje,
        TipoNotificacion tipo,
        LocalDateTime fecha,
        boolean leida,
        Long usuarioId) {

    public static NotificacionResponse from(Notificacion n) {
        return new NotificacionResponse(n.getId(), n.getMensaje(), n.getTipo(), n.getFecha(),
                n.isLeida(), n.getUsuario().getId());
    }
}
