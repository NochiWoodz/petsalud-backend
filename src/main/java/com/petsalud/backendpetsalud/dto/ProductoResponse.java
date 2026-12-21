package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Producto;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;

@Relation(collectionRelation = "productos", itemRelation = "producto")
public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        Integer stockMinimo,
        String categoria,
        boolean stockBajo) {

    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getStock(), p.getStockMinimo(), p.getCategoria(), p.bajoStockMinimo());
    }
}
