package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.RecompensaRequest;
import com.petsalud.backendpetsalud.dto.RecompensaResponse;
import com.petsalud.backendpetsalud.dto.SaldoPuntosResponse;
import com.petsalud.backendpetsalud.entity.Usuario;

import java.util.List;

public interface RecompensaService {

    RecompensaResponse abonar(Long usuarioId, RecompensaRequest request);

    RecompensaResponse canjear(Long usuarioId, RecompensaRequest request);

    RecompensaResponse obtener(Long id);

    List<RecompensaResponse> listarPorUsuario(Long usuarioId);

    SaldoPuntosResponse saldo(Long usuarioId);

    void eliminar(Long id);

    /** Uso interno: puntos automaticos por compras y servicios realizados. */
    void otorgarPuntos(Usuario usuario, int puntos, String descripcion);
}
