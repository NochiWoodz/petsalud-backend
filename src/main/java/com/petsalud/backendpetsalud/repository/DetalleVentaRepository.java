package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.dto.ProductoDemandaResponse;
import com.petsalud.backendpetsalud.entity.DetalleVenta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    /** Ranking de productos mas demandados (unidades vendidas y monto recaudado). */
    @Query("""
            select new com.petsalud.backendpetsalud.dto.ProductoDemandaResponse(
                d.producto.id, d.producto.nombre, d.producto.categoria, sum(d.cantidad), sum(d.subtotal))
            from DetalleVenta d
            group by d.producto.id, d.producto.nombre, d.producto.categoria
            order by sum(d.cantidad) desc
            """)
    List<ProductoDemandaResponse> productosMasVendidos(Pageable pageable);

    boolean existsByProductoId(Long productoId);
}
