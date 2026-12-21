package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.MascotaController;
import com.petsalud.backendpetsalud.controller.NotificacionController;
import com.petsalud.backendpetsalud.controller.RecompensaController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.controller.VentaController;
import com.petsalud.backendpetsalud.dto.UsuarioResponse;
import com.petsalud.backendpetsalud.entity.Rol;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Convierte un UsuarioResponse en un recurso HAL con enlaces de navegacion.
 * Los enlaces dependen del rol: solo un cliente tiene mascotas, compras y puntos.
 */
@Component
public class UsuarioModelAssembler implements RepresentationModelAssembler<UsuarioResponse, EntityModel<UsuarioResponse>> {

    @Override
    public EntityModel<UsuarioResponse> toModel(UsuarioResponse u) {
        EntityModel<UsuarioResponse> modelo = EntityModel.of(u,
                linkTo(methodOn(UsuarioController.class).obtener(u.id())).withSelfRel(),
                linkTo(methodOn(NotificacionController.class).listarPorUsuario(u.id(), false)).withRel("notificaciones"));
        if (u.rol() == Rol.CLIENTE) {
            modelo.add(linkTo(methodOn(MascotaController.class).listarPorPropietario(u.id())).withRel("mascotas"));
            modelo.add(linkTo(methodOn(VentaController.class).listarPorUsuario(u.id())).withRel("compras"));
            modelo.add(linkTo(methodOn(RecompensaController.class).saldo(u.id())).withRel("saldo-puntos"));
        }
        return modelo;
    }
}
