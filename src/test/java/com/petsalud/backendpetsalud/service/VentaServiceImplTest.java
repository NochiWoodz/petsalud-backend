package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ItemVentaRequest;
import com.petsalud.backendpetsalud.dto.ResumenVentasResponse;
import com.petsalud.backendpetsalud.dto.VentaRequest;
import com.petsalud.backendpetsalud.dto.VentaResponse;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.DetalleVentaRepository;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import com.petsalud.backendpetsalud.support.Datos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VentaServiceImplTest {

    @Mock VentaRepository ventaRepository;
    @Mock DetalleVentaRepository detalleVentaRepository;
    @Mock ProductoRepository productoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock RecompensaService recompensaService;
    @Mock InventarioService inventarioService;
    @Mock ControlAcceso controlAcceso;

    private VentaServiceImpl ventaService;
    private Usuario cliente;
    private Producto alimento;
    private Producto collar;

    @BeforeEach
    void setUp() {
        ventaService = new VentaServiceImpl(ventaRepository, detalleVentaRepository, productoRepository,
                usuarioRepository, recompensaService, inventarioService, controlAcceso, Datos.RELOJ, 1000);
        cliente = Datos.usuario(4L, Rol.CLIENTE);
        alimento = Datos.producto(1L, 54990, 10, 3);
        collar = Datos.producto(2L, 12500, 1, 2);
        when(controlAcceso.idUsuarioActual()).thenReturn(4L);
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findByIdParaActualizar(1L)).thenReturn(Optional.of(alimento));
        when(productoRepository.findByIdParaActualizar(2L)).thenReturn(Optional.of(collar));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta v = inv.getArgument(0);
            v.setId(50L);
            return v;
        });
    }

    @Test
    @DisplayName("Venta valida: descuenta stock, calcula total, abona puntos y revisa inventario")
    void ventaValida() {
        VentaResponse venta = ventaService.realizarVenta(new VentaRequest(List.of(
                new ItemVentaRequest(1L, 2), new ItemVentaRequest(2L, 1))));

        assertThat(venta.total()).isEqualByComparingTo("122480"); // 2 x 54.990 + 12.500
        assertThat(venta.puntosOtorgados()).isEqualTo(122);
        assertThat(venta.detalles()).hasSize(2);
        assertThat(alimento.getStock()).isEqualTo(8);
        assertThat(collar.getStock()).isZero();
        verify(recompensaService).otorgarPuntos(cliente, 122, "Compra #50");
        verify(inventarioService).verificarStock(alimento);
        verify(inventarioService).verificarStock(collar);
    }

    @Test
    @DisplayName("Stock insuficiente: se rechaza la venta completa y no se guarda nada")
    void stockInsuficiente() {
        VentaRequest request = new VentaRequest(List.of(new ItemVentaRequest(1L, 1), new ItemVentaRequest(2L, 5)));

        assertThatThrownBy(() -> ventaService.realizarVenta(request))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Stock insuficiente");
        verify(ventaRepository, never()).save(any());
        verifyNoInteractions(recompensaService);
    }

    @Test
    @DisplayName("Lineas repetidas del mismo producto se suman antes de validar el stock")
    void agrupaItemsRepetidos() {
        VentaRequest request = new VentaRequest(List.of(new ItemVentaRequest(2L, 1), new ItemVentaRequest(2L, 1)));

        assertThatThrownBy(() -> ventaService.realizarVenta(request)).isInstanceOf(ReglaNegocioException.class);
        verify(productoRepository, times(1)).findByIdParaActualizar(2L);
    }

    @Test
    @DisplayName("Producto inexistente: 404")
    void productoInexistente() {
        when(productoRepository.findByIdParaActualizar(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.realizarVenta(new VentaRequest(List.of(new ItemVentaRequest(99L, 1)))))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Puntos: 1 por cada $1.000, redondeado hacia abajo")
    void calculoDePuntos() {
        assertThat(ventaService.calcularPuntos(new BigDecimal("999"))).isZero();
        assertThat(ventaService.calcularPuntos(new BigDecimal("1000"))).isEqualTo(1);
        assertThat(ventaService.calcularPuntos(new BigDecimal("54990"))).isEqualTo(54);
    }

    @Test
    @DisplayName("Resumen de ventas: cantidad, monto total y ticket promedio")
    void resumenVentas() {
        Venta v1 = Venta.builder().total(new BigDecimal("10000")).build();
        Venta v2 = Venta.builder().total(new BigDecimal("20000")).build();
        when(ventaRepository.findByFechaBetween(any(), any())).thenReturn(List.of(v1, v2));

        ResumenVentasResponse r = ventaService.resumen(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31));

        assertThat(r.cantidadVentas()).isEqualTo(2);
        assertThat(r.montoTotal()).isEqualByComparingTo("30000");
        assertThat(r.ticketPromedio()).isEqualByComparingTo("15000");
    }
}
