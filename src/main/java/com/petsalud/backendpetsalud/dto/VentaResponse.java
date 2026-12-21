package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Venta;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Relation(collectionRelation = "ventas", itemRelation = "venta")
public record VentaResponse(
        Long id,
        LocalDateTime fecha,
        BigDecimal total,
        Integer puntosOtorgados,
        Long usuarioId,
        List<DetalleVentaResponse> detalles) {

    public static VentaResponse from(Venta v) {
        return new VentaResponse(v.getId(), v.getFecha(), v.getTotal(), v.getPuntosOtorgados(),
                v.getUsuario().getId(),
                v.getDetalles().stream().map(DetalleVentaResponse::from).toList());
    }
}
