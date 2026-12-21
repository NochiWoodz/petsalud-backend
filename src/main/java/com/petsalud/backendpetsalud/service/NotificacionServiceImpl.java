package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.NotificacionRequest;
import com.petsalud.backendpetsalud.dto.NotificacionResponse;
import com.petsalud.backendpetsalud.dto.OperacionResponse;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.TipoNotificacion;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.repository.NotificacionRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ControlAcceso controlAcceso;
    private final Clock clock;

    public NotificacionServiceImpl(NotificacionRepository notificacionRepository, UsuarioRepository usuarioRepository,
                                   ControlAcceso controlAcceso, Clock clock) {
        this.notificacionRepository = notificacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.controlAcceso = controlAcceso;
        this.clock = clock;
    }

    @Override
    @Transactional
    public NotificacionResponse enviar(Long usuarioId, NotificacionRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", usuarioId));
        return NotificacionResponse.from(guardar(usuario, request.tipo(), request.mensaje()));
    }

    @Override
    @Transactional
    public OperacionResponse difundirAClientes(NotificacionRequest request) {
        List<Usuario> clientes = usuarioRepository.findByRolAndActivoTrue(Rol.CLIENTE);
        clientes.forEach(c -> guardar(c, request.tipo(), request.mensaje()));
        return new OperacionResponse("Notificacion enviada a los clientes activos", clientes.size());
    }

    @Override
    public NotificacionResponse obtener(Long id) {
        Notificacion n = buscar(id);
        controlAcceso.verificarMismoUsuarioOAdmin(n.getUsuario().getId());
        return NotificacionResponse.from(n);
    }

    @Override
    public List<NotificacionResponse> listarPorUsuario(Long usuarioId, boolean soloNoLeidas) {
        controlAcceso.verificarMismoUsuarioOAdmin(usuarioId);
        List<Notificacion> lista = soloNoLeidas
                ? notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByFechaDesc(usuarioId)
                : notificacionRepository.findByUsuarioIdOrderByFechaDesc(usuarioId);
        return lista.stream().map(NotificacionResponse::from).toList();
    }

    @Override
    @Transactional
    public NotificacionResponse marcarComoLeida(Long id) {
        Notificacion n = buscar(id);
        controlAcceso.verificarMismoUsuarioOAdmin(n.getUsuario().getId());
        n.setLeida(true);
        return NotificacionResponse.from(n);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Notificacion n = buscar(id);
        controlAcceso.verificarMismoUsuarioOAdmin(n.getUsuario().getId());
        notificacionRepository.delete(n);
    }

    @Override
    @Transactional
    public void notificar(Usuario destinatario, TipoNotificacion tipo, String mensaje) {
        guardar(destinatario, tipo, mensaje);
    }

    @Override
    @Transactional
    public void notificarAdministradores(TipoNotificacion tipo, String mensaje) {
        usuarioRepository.findByRolAndActivoTrue(Rol.ADMIN).forEach(a -> guardar(a, tipo, mensaje));
    }

    private Notificacion guardar(Usuario usuario, TipoNotificacion tipo, String mensaje) {
        return notificacionRepository.save(Notificacion.builder()
                .usuario(usuario)
                .tipo(tipo)
                .mensaje(mensaje)
                .fecha(LocalDateTime.now(clock))
                .leida(false)
                .build());
    }

    private Notificacion buscar(Long id) {
        return notificacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Notificacion", id));
    }
}
