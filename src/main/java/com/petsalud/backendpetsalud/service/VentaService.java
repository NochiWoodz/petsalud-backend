package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ProductoDemandaResponse;
import com.petsalud.backendpetsalud.dto.ResumenVentasResponse;
import com.petsalud.backendpetsalud.dto.VentaRequest;
import com.petsalud.backendpetsalud.dto.VentaResponse;

import java.time.LocalDate;
import java.util.List;

public interface VentaService {

    VentaResponse realizarVenta(VentaRequest request);

    VentaResponse obtener(Long id);

    List<VentaResponse> listarPorUsuario(Long usuarioId);

    List<VentaResponse> listarTodas();

    List<ProductoDemandaResponse> productosMasVendidos(int limite);

    ResumenVentasResponse resumen(LocalDate desde, LocalDate hasta);
}
