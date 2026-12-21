package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.dto.CitaResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Enlaces condicionados al estado (HATEOAS como motor del estado de la aplicacion):
 * una cita cerrada ya no ofrece los enlaces "cancelar" ni "cambiar-estado".
 */
@Component
public class CitaModelAssembler implements RepresentationModelAssembler<CitaResponse, EntityModel<CitaResponse>> {

    @Override
    public EntityModel<CitaResponse> toModel(CitaResponse c) {
        EntityModel<CitaResponse> modelo = EntityModel.of(c,
                linkTo(methodOn(CitaController.class).obtener(c.id())).withSelfRel(),
                linkTo(methodOn(MascotaController.class).obtener(c.mascotaId())).withRel("mascota"),
                linkTo(methodOn(CitaController.class).listarPorMascota(c.mascotaId())).withRel("citas-de-la-mascota"));
        if (!c.estado().esFinal()) {
            modelo.add(linkTo(methodOn(CitaController.class).cancelar(c.id())).withRel("cancelar"));
            modelo.add(linkTo(methodOn(CitaController.class).cambiarEstado(c.id(), null)).withRel("cambiar-estado"));
        }
        return modelo;
    }
}
