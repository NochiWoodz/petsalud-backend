package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.InventarioController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.dto.PedidoProveedorResponse;
import com.petsalud.backendpetsalud.entity.EstadoPedido;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class PedidoProveedorModelAssembler
        implements RepresentationModelAssembler<PedidoProveedorResponse, EntityModel<PedidoProveedorResponse>> {

    @Override
    public EntityModel<PedidoProveedorResponse> toModel(PedidoProveedorResponse p) {
        EntityModel<PedidoProveedorResponse> modelo = EntityModel.of(p,
                linkTo(methodOn(ProductoController.class).obtener(p.productoId())).withRel("producto"),
                linkTo(methodOn(InventarioController.class).listarPedidos(null)).withRel("pedidos"));
        if (p.estado() == EstadoPedido.PENDIENTE) {
            modelo.add(linkTo(methodOn(InventarioController.class).recibirPedido(p.id())).withRel("recibir"));
        }
        return modelo;
    }
}
