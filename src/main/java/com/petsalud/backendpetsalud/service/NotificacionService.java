package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.NotificacionRequest;
import com.petsalud.backendpetsalud.dto.NotificacionResponse;
import com.petsalud.backendpetsalud.dto.OperacionResponse;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import com.petsalud.backendpetsalud.entity.Usuario;

import java.util.List;

public interface NotificacionService {

    NotificacionResponse enviar(Long usuarioId, NotificacionRequest request);

    /** Envia una promocion, campana de adopcion o evento a todos los clientes activos. */
    OperacionResponse difundirAClientes(NotificacionRequest request);

    NotificacionResponse obtener(Long id);

    List<NotificacionResponse> listarPorUsuario(Long usuarioId, boolean soloNoLeidas);

    NotificacionResponse marcarComoLeida(Long id);

    void eliminar(Long id);

    /** Uso interno de otros servicios (citas, recordatorios, inventario). */
    void notificar(Usuario destinatario, TipoNotificacion tipo, String mensaje);

    void notificarAdministradores(TipoNotificacion tipo, String mensaje);
}
