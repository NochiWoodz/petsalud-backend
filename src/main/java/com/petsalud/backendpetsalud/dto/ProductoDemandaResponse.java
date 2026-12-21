package com.petsalud.backendpetsalud.dto;

import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;

/** Fila del reporte de productos mas demandados (construida directamente por JPQL). */
@Relation(collectionRelation = "productosMasVendidos", itemRelation = "producto")
public record ProductoDemandaResponse(
        Long productoId,
        String nombre,
        String categoria,
        Long unidadesVendidas,
        BigDecimal montoRecaudado) {
}
