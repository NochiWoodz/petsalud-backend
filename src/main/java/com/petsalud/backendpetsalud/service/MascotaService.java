package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.MascotaRequest;
import com.petsalud.backendpetsalud.dto.MascotaResponse;

import java.util.List;

public interface MascotaService {

    MascotaResponse registrar(MascotaRequest request);

    MascotaResponse obtener(Long id);

    MascotaResponse actualizar(Long id, MascotaRequest request);

    void eliminar(Long id);

    List<MascotaResponse> listarPorPropietario(Long propietarioId);

    List<MascotaResponse> listarTodas();
}
