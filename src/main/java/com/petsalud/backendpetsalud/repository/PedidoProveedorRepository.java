package com.petsalud.backendpetsalud.repository;

import com.petsalud.backendpetsalud.entity.EstadoPedido;
import com.petsalud.backendpetsalud.entity.PedidoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoProveedorRepository extends JpaRepository<PedidoProveedor, Long> {

    boolean existsByProductoIdAndEstado(Long productoId, EstadoPedido estado);

    List<PedidoProveedor> findByEstadoOrderByFechaSolicitudDesc(EstadoPedido estado);

    List<PedidoProveedor> findAllByOrderByFechaSolicitudDesc();
}
