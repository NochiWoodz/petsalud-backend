package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.dto.ExpedienteResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ExpedienteModelAssembler implements RepresentationModelAssembler<ExpedienteResponse, EntityModel<ExpedienteResponse>> {

    @Override
    public EntityModel<ExpedienteResponse> toModel(ExpedienteResponse e) {
        return EntityModel.of(e,
                linkTo(methodOn(ExpedienteMedicoController.class).obtener(e.id())).withSelfRel(),
                linkTo(methodOn(MascotaController.class).obtener(e.mascotaId())).withRel("mascota"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarPorMascota(e.mascotaId())).withRel("historial-completo"));
    }
}
