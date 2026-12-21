package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.dto.RecompensaResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RecompensaModelAssembler implements RepresentationModelAssembler<RecompensaResponse, EntityModel<RecompensaResponse>> {

    @Override
    public EntityModel<RecompensaResponse> toModel(RecompensaResponse r) {
        return EntityModel.of(r,
                linkTo(methodOn(RecompensaController.class).obtener(r.id())).withSelfRel(),
                linkTo(methodOn(RecompensaController.class).saldo(r.usuarioId())).withRel("saldo"),
                linkTo(methodOn(RecompensaController.class).listarPorUsuario(r.usuarioId())).withRel("movimientos"));
    }
}
