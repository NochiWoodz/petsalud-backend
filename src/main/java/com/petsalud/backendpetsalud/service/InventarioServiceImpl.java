package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.PedidoProveedorResponse;
import com.petsalud.backendpetsalud.entity.EstadoPedido;
import com.petsalud.backendpetsalud.entity.PedidoProveedor;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.PedidoProveedorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InventarioServiceImpl implements InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioServiceImpl.class);

    private final PedidoProveedorRepository pedidoRepository;
    private final NotificacionService notificacionService;
    private final Clock clock;
    private final int cantidadReposicion;

    public InventarioServiceImpl(PedidoProveedorRepository pedidoRepository, NotificacionService notificacionService,
                                 Clock clock, @Value("${petsalud.negocio.cantidad-reposicion}") int cantidadReposicion) {
        this.pedidoRepository = pedidoRepository;
        this.notificacionService = notificacionService;
        this.clock = clock;
        this.cantidadReposicion = cantidadReposicion;
    }

    @Override
    @Transactional
    public void verificarStock(Producto producto) {
        if (!producto.bajoStockMinimo()
                || pedidoRepository.existsByProductoIdAndEstado(producto.getId(), EstadoPedido.PENDIENTE)) {
            return;
        }
        int cantidad = Math.max(cantidadReposicion, producto.getStockMinimo() * 2);
        PedidoProveedor pedido = pedidoRepository.save(PedidoProveedor.builder()
                .producto(producto)
                .cantidad(cantidad)
                .estado(EstadoPedido.PENDIENTE)
                .fechaSolicitud(LocalDateTime.now(clock))
                .build());
        log.info("Pedido automatico #{} generado para producto {} (stock={}, minimo={})",
                pedido.getId(), producto.getId(), producto.getStock(), producto.getStockMinimo());
        notificacionService.notificarAdministradores(TipoNotificacion.INVENTARIO,
                "Stock bajo de '" + producto.getNombre() + "' (" + producto.getStock() + " unidades). "
                        + "Se genero el pedido automatico #" + pedido.getId() + " por " + cantidad + " unidades.");
    }

    @Override
    public List<PedidoProveedorResponse> listarPedidos(EstadoPedido estado) {
        List<PedidoProveedor> pedidos = estado == null
                ? pedidoRepository.findAllByOrderByFechaSolicitudDesc()
                : pedidoRepository.findByEstadoOrderByFechaSolicitudDesc(estado);
        return pedidos.stream().map(PedidoProveedorResponse::from).toList();
    }

    @Override
    @Transactional
    public PedidoProveedorResponse recibirPedido(Long pedidoId) {
        PedidoProveedor pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido", pedidoId));
        if (pedido.getEstado() == EstadoPedido.RECIBIDO) {
            throw new ReglaNegocioException("El pedido ya fue recibido");
        }
        Producto producto = pedido.getProducto();
        producto.setStock(producto.getStock() + pedido.getCantidad());
        pedido.setEstado(EstadoPedido.RECIBIDO);
        pedido.setFechaRecepcion(LocalDateTime.now(clock));
        return PedidoProveedorResponse.from(pedido);
    }
}
