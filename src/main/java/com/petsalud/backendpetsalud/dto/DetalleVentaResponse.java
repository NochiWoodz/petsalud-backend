package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.DetalleVenta;

import java.math.BigDecimal;

public record DetalleVentaResponse(
        Long productoId,
        String productoNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {

    public static DetalleVentaResponse from(DetalleVenta d) {
        return new DetalleVentaResponse(d.getProducto().getId(), d.getProducto().getNombre(),
                d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal());
    }
}
