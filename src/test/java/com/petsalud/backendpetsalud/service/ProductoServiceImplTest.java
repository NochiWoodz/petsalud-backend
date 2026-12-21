package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ProductoRequest;
import com.petsalud.backendpetsalud.dto.ProductoResponse;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.exception.RecursoDuplicadoException;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.DetalleVentaRepository;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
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
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ProductoServiceImplTest {

    @Mock ProductoRepository productoRepository;
    @Mock DetalleVentaRepository detalleVentaRepository;
    @Mock InventarioService inventarioService;

    private ProductoServiceImpl productoService;

    @BeforeEach
    void setUp() {
        productoService = new ProductoServiceImpl(productoRepository, detalleVentaRepository, inventarioService);
    }

    private ProductoRequest request(String nombre, int stock, int minimo) {
        return new ProductoRequest(nombre, "desc", new BigDecimal("15990"), stock, minimo, "Accesorios");
    }

    @Test
    @DisplayName("Crear producto: guarda y verifica el umbral de stock")
    void crear() {
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(20L);
            return p;
        });

        ProductoResponse respuesta = productoService.crear(request("  Correa retractil  ", 4, 5));

        assertThat(respuesta.id()).isEqualTo(20L);
        assertThat(respuesta.nombre()).isEqualTo("Correa retractil");
        assertThat(respuesta.stockBajo()).isTrue();
        verify(inventarioService).verificarStock(any(Producto.class));
    }

    @Test
    @DisplayName("Nombre duplicado: 409")
    void nombreDuplicado() {
        when(productoRepository.existsByNombreIgnoreCase("Correa")).thenReturn(true);

        assertThatThrownBy(() -> productoService.crear(request("Correa", 4, 1)))
                .isInstanceOf(RecursoDuplicadoException.class);
        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se elimina un producto con ventas (se preserva el historial)")
    void noEliminaConVentas() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(Datos.producto(1L, 1000, 1, 1)));
        when(detalleVentaRepository.existsByProductoId(1L)).thenReturn(true);

        assertThatThrownBy(() -> productoService.eliminar(1L)).isInstanceOf(ReglaNegocioException.class);
        verify(productoRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Producto inexistente: 404")
    void inexistente() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("Stock bajo sin umbral usa el stock minimo de cada producto")
    void stockBajoPorMinimo() {
        when(productoRepository.findBajoStockMinimo()).thenReturn(List.of(Datos.producto(1L, 1000, 2, 5)));

        assertThat(productoService.listarStockBajo(null)).hasSize(1).allMatch(ProductoResponse::stockBajo);
        verify(productoRepository, never()).findByStockLessThan(any());
    }
}
