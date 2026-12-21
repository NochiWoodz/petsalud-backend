package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.dto.VentaResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class VentaModelAssembler implements RepresentationModelAssembler<VentaResponse, EntityModel<VentaResponse>> {

    @Override
    public EntityModel<VentaResponse> toModel(VentaResponse v) {
        return EntityModel.of(v,
                linkTo(methodOn(VentaController.class).obtener(v.id())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtener(v.usuarioId())).withRel("comprador"),
                linkTo(methodOn(VentaController.class).listarPorUsuario(v.usuarioId())).withRel("compras-del-usuario"),
                linkTo(methodOn(RecompensaController.class).saldo(v.usuarioId())).withRel("saldo-puntos"));
    }
}
