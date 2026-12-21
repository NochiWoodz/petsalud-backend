package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ExpedienteRequest;
import com.petsalud.backendpetsalud.dto.ExpedienteResponse;

import java.util.List;

public interface ExpedienteMedicoService {

    ExpedienteResponse agregarRegistro(ExpedienteRequest request);

    ExpedienteResponse obtener(Long id);

    List<ExpedienteResponse> listarPorMascota(Long mascotaId);

    void eliminar(Long id);
}
