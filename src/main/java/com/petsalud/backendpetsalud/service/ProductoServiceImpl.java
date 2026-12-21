package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ProductoRequest;
import com.petsalud.backendpetsalud.dto.ProductoResponse;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.exception.RecursoDuplicadoException;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.DetalleVentaRepository;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final InventarioService inventarioService;

    public ProductoServiceImpl(ProductoRepository productoRepository, DetalleVentaRepository detalleVentaRepository,
                               InventarioService inventarioService) {
        this.productoRepository = productoRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.inventarioService = inventarioService;
    }

    @Override
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        if (productoRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new RecursoDuplicadoException("Ya existe un producto con ese nombre");
        }
        Producto producto = new Producto();
        copiarDatos(request, producto);
        Producto guardado = productoRepository.save(producto);
        inventarioService.verificarStock(guardado);
        return ProductoResponse.from(guardado);
    }

    @Override
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.from(buscar(id));
    }

    @Override
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        String nuevoNombre = request.nombre().trim();
        if (!producto.getNombre().equalsIgnoreCase(nuevoNombre) && productoRepository.existsByNombreIgnoreCase(nuevoNombre)) {
            throw new RecursoDuplicadoException("Ya existe un producto con ese nombre");
        }
        copiarDatos(request, producto);
        inventarioService.verificarStock(producto);
        return ProductoResponse.from(producto);
    }

    /** Un producto con ventas registradas no se elimina para no romper el historial de compras. */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscar(id);
        if (detalleVentaRepository.existsByProductoId(id)) {
            throw new ReglaNegocioException("El producto tiene ventas asociadas; actualice su stock a 0 en lugar de eliminarlo");
        }
        productoRepository.delete(producto);
    }

    @Override
    public List<ProductoResponse> listar(String categoria) {
        List<Producto> productos = (categoria == null || categoria.isBlank())
                ? productoRepository.findAll()
                : productoRepository.findByCategoriaIgnoreCase(categoria.trim());
        return productos.stream().map(ProductoResponse::from).toList();
    }

    @Override
    public List<ProductoResponse> listarStockBajo(Integer umbral) {
        List<Producto> productos = umbral == null
                ? productoRepository.findBajoStockMinimo()
                : productoRepository.findByStockLessThan(umbral);
        return productos.stream().map(ProductoResponse::from).toList();
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    private static void copiarDatos(ProductoRequest request, Producto producto) {
        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion());
        producto.setPrecio(request.precio());
        producto.setStock(request.stock());
        producto.setStockMinimo(request.stockMinimo());
        producto.setCategoria(request.categoria().trim());
    }
}
