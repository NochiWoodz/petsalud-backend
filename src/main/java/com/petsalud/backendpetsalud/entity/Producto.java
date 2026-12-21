package com.petsalud.backendpetsalud.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock;

    /** Umbral bajo el cual se genera automaticamente un pedido al proveedor. */
    @Column(nullable = false)
    private Integer stockMinimo;

    @Column(nullable = false, length = 40)
    private String categoria;

    public boolean bajoStockMinimo() {
        return stock != null && stockMinimo != null && stock <= stockMinimo;
    }
}
