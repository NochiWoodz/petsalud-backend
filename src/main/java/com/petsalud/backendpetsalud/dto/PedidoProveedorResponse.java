package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.EstadoPedido;
import com.petsalud.backendpetsalud.entity.PedidoProveedor;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Relation(collectionRelation = "pedidos", itemRelation = "pedido")
public record PedidoProveedorResponse(
        Long id,
        Long productoId,
        String productoNombre,
        Integer cantidad,
        EstadoPedido estado,
        LocalDateTime fechaSolicitud,
        LocalDateTime fechaRecepcion) {

    public static PedidoProveedorResponse from(PedidoProveedor p) {
        return new PedidoProveedorResponse(p.getId(), p.getProducto().getId(), p.getProducto().getNombre(),
                p.getCantidad(), p.getEstado(), p.getFechaSolicitud(), p.getFechaRecepcion());
    }
}
