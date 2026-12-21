package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ProductoRequest;
import com.petsalud.backendpetsalud.dto.ProductoResponse;

import java.util.List;

public interface ProductoService {

    ProductoResponse crear(ProductoRequest request);

    ProductoResponse obtener(Long id);

    ProductoResponse actualizar(Long id, ProductoRequest request);

    void eliminar(Long id);

    List<ProductoResponse> listar(String categoria);

    /** Sin umbral: productos bajo su propio stock minimo. Con umbral: stock menor al valor indicado. */
    List<ProductoResponse> listarStockBajo(Integer umbral);
}
