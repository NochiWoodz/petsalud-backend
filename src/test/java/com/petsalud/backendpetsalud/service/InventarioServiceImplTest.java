package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.PedidoProveedorResponse;
import com.petsalud.backendpetsalud.entity.EstadoPedido;
import com.petsalud.backendpetsalud.entity.PedidoProveedor;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.PedidoProveedorRepository;
import com.petsalud.backendpetsalud.support.Datos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InventarioServiceImplTest {

    @Mock PedidoProveedorRepository pedidoRepository;
    @Mock NotificacionService notificacionService;

    private InventarioServiceImpl inventarioService;

    @BeforeEach
    void setUp() {
        inventarioService = new InventarioServiceImpl(pedidoRepository, notificacionService, Datos.RELOJ, 50);
        when(pedidoRepository.save(any(PedidoProveedor.class))).thenAnswer(inv -> {
            PedidoProveedor p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
    }

    @Test
    @DisplayName("Stock en o bajo el minimo: genera pedido automatico y avisa a los administradores")
    void generaPedidoAutomatico() {
        Producto producto = Datos.producto(3L, 38990, 5, 5);

        inventarioService.verificarStock(producto);

        ArgumentCaptor<PedidoProveedor> captor = ArgumentCaptor.forClass(PedidoProveedor.class);
        verify(pedidoRepository).save(captor.capture());
        assertThat(captor.getValue().getCantidad()).isEqualTo(50);
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoPedido.PENDIENTE);
        verify(notificacionService).notificarAdministradores(eq(TipoNotificacion.INVENTARIO), contains("pedido automatico"));
    }

    @Test
    @DisplayName("No duplica pedidos si ya existe uno pendiente para el producto")
    void noDuplicaPedidos() {
        when(pedidoRepository.existsByProductoIdAndEstado(3L, EstadoPedido.PENDIENTE)).thenReturn(true);

        inventarioService.verificarStock(Datos.producto(3L, 38990, 2, 5));

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Con stock suficiente no se genera pedido")
    void stockSuficiente() {
        inventarioService.verificarStock(Datos.producto(3L, 38990, 20, 5));

        verify(pedidoRepository, never()).save(any());
        verifyNoInteractions(notificacionService);
    }

    @Test
    @DisplayName("Recibir pedido suma la cantidad al stock y lo marca RECIBIDO; no se puede recibir dos veces")
    void recibirPedido() {
        Producto producto = Datos.producto(3L, 38990, 2, 5);
        PedidoProveedor pedido = PedidoProveedor.builder().id(8L).producto(producto).cantidad(50)
                .estado(EstadoPedido.PENDIENTE).fechaSolicitud(Datos.AHORA).build();
        when(pedidoRepository.findById(8L)).thenReturn(Optional.of(pedido));

        PedidoProveedorResponse respuesta = inventarioService.recibirPedido(8L);

        assertThat(producto.getStock()).isEqualTo(52);
        assertThat(respuesta.estado()).isEqualTo(EstadoPedido.RECIBIDO);
        assertThatThrownBy(() -> inventarioService.recibirPedido(8L)).isInstanceOf(ReglaNegocioException.class);
    }
}
