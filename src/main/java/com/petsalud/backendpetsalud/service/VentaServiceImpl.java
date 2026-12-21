package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.*;
import com.petsalud.backendpetsalud.entity.DetalleVenta;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.DetalleVentaRepository;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class VentaServiceImpl implements VentaService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecompensaService recompensaService;
    private final InventarioService inventarioService;
    private final ControlAcceso controlAcceso;
    private final Clock clock;
    private final BigDecimal pesosPorPunto;

    public VentaServiceImpl(VentaRepository ventaRepository, DetalleVentaRepository detalleVentaRepository,
                            ProductoRepository productoRepository, UsuarioRepository usuarioRepository,
                            RecompensaService recompensaService, InventarioService inventarioService,
                            ControlAcceso controlAcceso, Clock clock,
                            @Value("${petsalud.negocio.pesos-por-punto}") int pesosPorPunto) {
        this.ventaRepository = ventaRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.recompensaService = recompensaService;
        this.inventarioService = inventarioService;
        this.controlAcceso = controlAcceso;
        this.clock = clock;
        this.pesosPorPunto = BigDecimal.valueOf(pesosPorPunto);
    }

    /**
     * Venta atomica (@Transactional): si un solo producto no tiene stock, no se
     * descuenta nada (el proyecto base descontaba stock producto a producto sin
     * transaccion y podia dejar el inventario inconsistente). Cada producto se lee
     * con bloqueo pesimista para evitar sobreventa ante compras simultaneas.
     */
    @Override
    @Transactional
    public VentaResponse realizarVenta(VentaRequest request) {
        Long usuarioId = controlAcceso.idUsuarioActual();
        Usuario comprador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", usuarioId));

        Venta venta = Venta.builder()
                .usuario(comprador)
                .fecha(LocalDateTime.now(clock))
                .total(BigDecimal.ZERO)
                .puntosOtorgados(0)
                .build();

        // Paso 1: bloquear y validar TODOS los productos antes de modificar ninguno
        Map<Long, Integer> items = agruparItems(request.items());
        List<Producto> afectados = new ArrayList<>();
        for (Map.Entry<Long, Integer> item : items.entrySet()) {
            Producto producto = productoRepository.findByIdParaActualizar(item.getKey())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto", item.getKey()));
            if (producto.getStock() < item.getValue()) {
                throw new ReglaNegocioException("Stock insuficiente para '" + producto.getNombre()
                        + "': disponible " + producto.getStock() + ", solicitado " + item.getValue());
            }
            afectados.add(producto);
        }

        // Paso 2: con todo validado, descontar stock y armar el detalle
        BigDecimal total = BigDecimal.ZERO;
        for (Producto producto : afectados) {
            int cantidad = items.get(producto.getId());
            producto.setStock(producto.getStock() - cantidad);
            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            venta.agregarDetalle(DetalleVenta.builder()
                    .producto(producto)
                    .cantidad(cantidad)
                    .precioUnitario(producto.getPrecio())
                    .subtotal(subtotal)
                    .build());
            total = total.add(subtotal);
        }

        int puntos = calcularPuntos(total);
        venta.setTotal(total);
        venta.setPuntosOtorgados(puntos);
        Venta guardada = ventaRepository.save(venta);

        recompensaService.otorgarPuntos(comprador, puntos, "Compra #" + guardada.getId());
        afectados.forEach(inventarioService::verificarStock);
        return VentaResponse.from(guardada);
    }

    @Override
    public VentaResponse obtener(Long id) {
        Venta venta = ventaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Venta", id));
        controlAcceso.verificarMismoUsuarioOAdmin(venta.getUsuario().getId());
        return VentaResponse.from(venta);
    }

    @Override
    public List<VentaResponse> listarPorUsuario(Long usuarioId) {
        controlAcceso.verificarMismoUsuarioOAdmin(usuarioId);
        return ventaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream().map(VentaResponse::from).toList();
    }

    @Override
    public List<VentaResponse> listarTodas() {
        return ventaRepository.findAll().stream().map(VentaResponse::from).toList();
    }

    @Override
    public List<ProductoDemandaResponse> productosMasVendidos(int limite) {
        int tope = Math.min(Math.max(limite, 1), 50);
        return detalleVentaRepository.productosMasVendidos(PageRequest.of(0, tope));
    }

    @Override
    public ResumenVentasResponse resumen(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha 'desde' debe ser anterior o igual a 'hasta'");
        }
        List<Venta> ventas = ventaRepository.findByFechaBetween(desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
        BigDecimal monto = ventas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal promedio = ventas.isEmpty()
                ? BigDecimal.ZERO
                : monto.divide(BigDecimal.valueOf(ventas.size()), 0, RoundingMode.HALF_UP);
        return new ResumenVentasResponse(desde, hasta, ventas.size(), monto, promedio);
    }

    /** 1 punto por cada $1.000 (configurable), redondeado hacia abajo. */
    int calcularPuntos(BigDecimal total) {
        return total.divide(pesosPorPunto, 0, RoundingMode.DOWN).intValue();
    }

    /** Une lineas repetidas del mismo producto para validar el stock sobre el total pedido. */
    private static Map<Long, Integer> agruparItems(List<ItemVentaRequest> items) {
        Map<Long, Integer> agrupados = new LinkedHashMap<>();
        items.forEach(i -> agrupados.merge(i.productoId(), i.cantidad(), Integer::sum));
        return agrupados;
    }
}
