package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.dto.NotificacionResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class NotificacionModelAssembler
        implements RepresentationModelAssembler<NotificacionResponse, EntityModel<NotificacionResponse>> {

    @Override
    public EntityModel<NotificacionResponse> toModel(NotificacionResponse n) {
        EntityModel<NotificacionResponse> modelo = EntityModel.of(n,
                linkTo(methodOn(NotificacionController.class).obtener(n.id())).withSelfRel(),
                linkTo(methodOn(NotificacionController.class).listarPorUsuario(n.usuarioId(), false)).withRel("bandeja"));
        if (!n.leida()) {
            modelo.add(linkTo(methodOn(NotificacionController.class).marcarComoLeida(n.id())).withRel("marcar-leida"));
        }
        return modelo;
    }
}
