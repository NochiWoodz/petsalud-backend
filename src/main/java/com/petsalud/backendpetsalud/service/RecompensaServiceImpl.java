package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.RecompensaRequest;
import com.petsalud.backendpetsalud.dto.RecompensaResponse;
import com.petsalud.backendpetsalud.dto.SaldoPuntosResponse;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.TipoMovimientoPuntos;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.exception.RecursoNoEncontradoException;
import com.petsalud.backendpetsalud.exception.ReglaNegocioException;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.security.ControlAcceso;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RecompensaServiceImpl implements RecompensaService {

    private final RecompensaRepository recompensaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ControlAcceso controlAcceso;
    private final Clock clock;

    public RecompensaServiceImpl(RecompensaRepository recompensaRepository, UsuarioRepository usuarioRepository,
                                 ControlAcceso controlAcceso, Clock clock) {
        this.recompensaRepository = recompensaRepository;
        this.usuarioRepository = usuarioRepository;
        this.controlAcceso = controlAcceso;
        this.clock = clock;
    }

    @Override
    @Transactional
    public RecompensaResponse abonar(Long usuarioId, RecompensaRequest request) {
        Usuario usuario = buscarUsuario(usuarioId);
        return RecompensaResponse.from(guardar(usuario, request.puntos(), request.descripcion(),
                TipoMovimientoPuntos.ACUMULACION));
    }

    @Override
    @Transactional
    public RecompensaResponse canjear(Long usuarioId, RecompensaRequest request) {
        controlAcceso.verificarMismoUsuarioOAdmin(usuarioId);
        Usuario usuario = buscarUsuario(usuarioId);
        long saldo = recompensaRepository.saldoPorUsuario(usuarioId);
        if (saldo < request.puntos()) {
            throw new ReglaNegocioException("Saldo insuficiente: dispone de " + saldo + " puntos");
        }
        return RecompensaResponse.from(guardar(usuario, -request.puntos(), request.descripcion(),
                TipoMovimientoPuntos.CANJE));
    }

    @Override
    public RecompensaResponse obtener(Long id) {
        Recompensa r = recompensaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recompensa", id));
        controlAcceso.verificarMismoUsuarioOAdmin(r.getUsuario().getId());
        return RecompensaResponse.from(r);
    }

    @Override
    public List<RecompensaResponse> listarPorUsuario(Long usuarioId) {
        controlAcceso.verificarMismoUsuarioOAdmin(usuarioId);
        return recompensaRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream()
                .map(RecompensaResponse::from).toList();
    }

    @Override
    public SaldoPuntosResponse saldo(Long usuarioId) {
        controlAcceso.verificarMismoUsuarioOAdmin(usuarioId);
        return new SaldoPuntosResponse(usuarioId, recompensaRepository.saldoPorUsuario(usuarioId));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!recompensaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Recompensa", id);
        }
        recompensaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void otorgarPuntos(Usuario usuario, int puntos, String descripcion) {
        if (puntos > 0) {
            guardar(usuario, puntos, descripcion, TipoMovimientoPuntos.ACUMULACION);
        }
    }

    private Recompensa guardar(Usuario usuario, int puntos, String descripcion, TipoMovimientoPuntos tipo) {
        return recompensaRepository.save(Recompensa.builder()
                .usuario(usuario)
                .puntos(puntos)
                .descripcion(descripcion)
                .tipo(tipo)
                .fecha(LocalDateTime.now(clock))
                .build());
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
}
