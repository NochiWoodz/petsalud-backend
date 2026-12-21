package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.dto.MascotaResponse;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MascotaModelAssembler implements RepresentationModelAssembler<MascotaResponse, EntityModel<MascotaResponse>> {

    @Override
    public EntityModel<MascotaResponse> toModel(MascotaResponse m) {
        return EntityModel.of(m,
                linkTo(methodOn(MascotaController.class).obtener(m.id())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtener(m.propietarioId())).withRel("propietario"),
                linkTo(methodOn(CitaController.class).listarPorMascota(m.id())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarPorMascota(m.id())).withRel("historial-medico"),
                linkTo(methodOn(MascotaController.class).listarPorPropietario(m.propietarioId())).withRel("mascotas-del-propietario"));
    }
}
