package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.InventarioController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.dto.ProductoResponse;
import com.petsalud.backendpetsalud.entity.EstadoPedido;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<ProductoResponse, EntityModel<ProductoResponse>> {

    @Override
    public EntityModel<ProductoResponse> toModel(ProductoResponse p) {
        EntityModel<ProductoResponse> modelo = EntityModel.of(p,
                linkTo(methodOn(ProductoController.class).obtener(p.id())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listar(p.categoria())).withRel("misma-categoria"),
                linkTo(methodOn(ProductoController.class).listar(null)).withRel("catalogo"));
        if (p.stockBajo()) {
            modelo.add(linkTo(methodOn(InventarioController.class).listarPedidos(EstadoPedido.PENDIENTE))
                    .withRel("pedidos-pendientes"));
        }
        return modelo;
    }
}
